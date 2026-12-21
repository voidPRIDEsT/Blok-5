package org.skipass;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HttpResponseException;
import org.skipass.billing.Billing;
import org.skipass.exception.DataAccessException;
import org.skipass.exception.DuplicateSubscriptionException;
import org.skipass.exception.InsufficientFundsException;
import org.skipass.exception.InvalidEmailException;
import org.skipass.exception.InvalidPromoCodeException;
import org.skipass.exception.InvalidSubscriptionException;
import org.skipass.exception.PromoCodeExpiredException;
import org.skipass.exception.SubscriptionNotFoundException;
import org.skipass.repository.SubscriptionRepository;
import org.skipass.service.impl.EmailNotification;
import org.skipass.web.SubscriptionController;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Точка входа REST-сервера. Запуск: SkiPassWebApp (или java -jar target/skipass-1.0.jar [порт]). */
public class SkiPassWebApp {

    // та же БД, что и в лабораторных 4.1 / 4.2
    private static final String JDBC_URL = "jdbc:h2:./data/skipass_db";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";
    private static final int DEFAULT_PORT = 8080;

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;

        SubscriptionRepository repository = new SubscriptionRepository(JDBC_URL, DB_USER, DB_PASSWORD);
        repository.initDatabase();

        // пул из 3 фоновых потоков: письма отправляются не в потоке HTTP-запроса
        ExecutorService notificationExecutor = Executors.newFixedThreadPool(3);
        // отправка письма имитирует сеть: 2 секунды
        Billing billing = new Billing(new EmailNotification(5000), repository, notificationExecutor);

        Javalin app = createApp(billing);
        app.start(port);
        System.out.println("SkiPass REST API запущен: http://localhost:" + port + "/api/subscriptions");

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            app.stop();
            notificationExecutor.shutdown();
        }));
    }

    public static Javalin createApp(Billing billing) {
        SubscriptionController controller = new SubscriptionController(billing);

        Javalin app = Javalin.create(config -> {
            config.http.defaultContentType = "application/json; charset=utf-8";
        });

        // ---------- маршруты ----------
        app.get("/api/subscriptions", controller::getAll);
        app.get("/api/subscriptions/vip", controller::getVip);
        app.post("/api/subscriptions", controller::create);
        app.post("/api/billing/pay", controller::pay);
        app.post("/api/billing/deposit", controller::deposit);

        // ---------- исключения -> HTTP-статусы + JSON {"error": "..."} ----------
        // 400: некорректные данные от клиента
        app.exception(InvalidSubscriptionException.class, (e, ctx) -> error(ctx, 400, e.getMessage()));
        app.exception(IllegalArgumentException.class, (e, ctx) -> error(ctx, 400, e.getMessage()));
        app.exception(InvalidEmailException.class, (e, ctx) -> error(ctx, 400, e.getMessage()));
        app.exception(InvalidPromoCodeException.class, (e, ctx) -> error(ctx, 400, e.getMessage()));
        app.exception(PromoCodeExpiredException.class, (e, ctx) -> error(ctx, 400, e.getMessage()));
        app.exception(JsonProcessingException.class,
                (e, ctx) -> error(ctx, 400, "Некорректный JSON в теле запроса: " + e.getOriginalMessage()));
        // 404: подписка не найдена
        app.exception(SubscriptionNotFoundException.class, (e, ctx) -> error(ctx, 404, e.getMessage()));
        // 409: такой email уже есть
        app.exception(DuplicateSubscriptionException.class, (e, ctx) -> error(ctx, 409, e.getMessage()));
        // 402: не хватает денег на балансе
        app.exception(InsufficientFundsException.class, (e, ctx) -> error(ctx, 402, e.getMessage()));
        // стандартные ошибки Javalin (например, 404 для неизвестного адреса)
        app.exception(HttpResponseException.class, (e, ctx) -> error(ctx, e.getStatus(), e.getMessage()));
        // 500: ошибки БД и всё остальное
        app.exception(DataAccessException.class,
                (e, ctx) -> error(ctx, 500, "Ошибка базы данных: " + e.getMessage()));
        app.exception(Exception.class,
                (e, ctx) -> error(ctx, 500, "Внутренняя ошибка сервера: " + e.getMessage()));

        return app;
    }

    private static void error(Context ctx, int status, String message) {
        ctx.status(status).json(Map.of("error", String.valueOf(message)));
    }
}
