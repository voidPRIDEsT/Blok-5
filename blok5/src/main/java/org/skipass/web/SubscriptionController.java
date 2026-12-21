package org.skipass.web;

import io.javalin.http.Context;
import org.skipass.billing.Billing;
import org.skipass.exception.DuplicateSubscriptionException;
import org.skipass.exception.InsufficientFundsException;
import org.skipass.exception.InvalidSubscriptionException;
import org.skipass.exception.SubscriptionNotFoundException;
import org.skipass.model.CorporateSubscription;
import org.skipass.model.Instructor;
import org.skipass.model.SkiPass;
import org.skipass.model.UserSubscription;
import org.skipass.web.dto.CreateSubscriptionRequest;
import org.skipass.web.dto.DepositRequest;
import org.skipass.web.dto.OptionRequest;
import org.skipass.web.dto.PaymentRequest;
import org.skipass.web.dto.SubscriptionResponse;

import java.util.List;
import java.util.Map;

/** HTTP-слой: принимает запросы, вызывает только Billing, отдаёт JSON. Ошибки превращаются в статусы в SkiPassWebApp. */
public class SubscriptionController {

    private static final double DEFAULT_VIP_MIN = 1000.0;

    private final Billing billing;

    public SubscriptionController(Billing billing) {
        this.billing = billing;
    }

    // GET /api/subscriptions
    public void getAll(Context ctx) {
        List<SubscriptionResponse> body = billing.getAllSubscriptions().stream()
                .map(SubscriptionResponse::from)
                .toList();
        ctx.status(200).json(body);
    }

    // GET /api/subscriptions/vip?min=1000
    public void getVip(Context ctx) {
        String minParam = ctx.queryParam("min");
        double minPrice = DEFAULT_VIP_MIN;
        if (minParam != null && !minParam.isBlank()) {
            try {
                minPrice = Double.parseDouble(minParam.trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Параметр 'min' должен быть числом");
            }
        }
        List<SubscriptionResponse> body = billing.findVipClients(minPrice).stream()
                .map(SubscriptionResponse::from)
                .toList();
        ctx.status(200).json(body);
    }

    // POST /api/subscriptions
    public void create(Context ctx) throws DuplicateSubscriptionException {
        CreateSubscriptionRequest req = ctx.bodyAsClass(CreateSubscriptionRequest.class);
        if (req.getEmail() == null || req.getEmail().isBlank()) {
            throw new InvalidSubscriptionException("Поле 'email' обязательно для заполнения");
        }
        String planName = (req.getPlanName() == null || req.getPlanName().isBlank())
                ? req.getTariff() : req.getPlanName();

        SkiPass sub;
        if ("CORPORATE".equalsIgnoreCase(req.getType())) {
            sub = new CorporateSubscription(req.getOwnerName(), planName, req.getBasePrice(),
                    req.getTariff(), req.getLicensesCount());
        } else if ("USER".equalsIgnoreCase(req.getType())) {
            sub = new UserSubscription(req.getOwnerName(), planName, req.getBasePrice(), req.getTariff());
        } else {
            throw new InvalidSubscriptionException(
                    "Неизвестный тип подписки: " + req.getType() + ". Ожидается USER или CORPORATE");
        }
        sub.setPhone(req.getPhone());

        if (req.getOptions() != null) {
            for (OptionRequest option : req.getOptions()) {
                sub.hireInstructor(new Instructor(option.getName(), option.getPrice()), option.getHours());
            }
        }
        if (req.getBalance() > 0) {
            sub.deposit(req.getBalance());
        }

        billing.registerSubscription(req.getEmail(), sub);

        ctx.status(201).json(Map.of(
                "message", "Подписка успешно зарегистрирована",
                "email", req.getEmail(),
                "totalPrice", sub.calculateBillingPrice()));
    }

    // POST /api/billing/pay
    public void pay(Context ctx) throws SubscriptionNotFoundException, InsufficientFundsException {
        PaymentRequest req = ctx.bodyAsClass(PaymentRequest.class);
        if (req.getEmail() == null || req.getEmail().isBlank()) {
            throw new IllegalArgumentException("Укажите 'email' для проведения оплаты");
        }
        double charged = billing.processPaymentByEmail(req.getEmail());
        ctx.status(200).json(Map.of(
                "status", "PAID",
                "message", "Оплата для " + req.getEmail() + " успешно проведена",
                "chargedAmount", charged));
    }

    // POST /api/billing/deposit — пополнение баланса, чтобы было чем платить
    public void deposit(Context ctx) throws SubscriptionNotFoundException {
        DepositRequest req = ctx.bodyAsClass(DepositRequest.class);
        if (req.getEmail() == null || req.getEmail().isBlank()) {
            throw new IllegalArgumentException("Укажите 'email' для пополнения баланса");
        }
        billing.depositByEmail(req.getEmail(), req.getAmount());
        ctx.status(200).json(Map.of(
                "status", "DEPOSITED",
                "message", "Баланс " + req.getEmail() + " пополнен на " + req.getAmount() + " руб."));
    }
}
