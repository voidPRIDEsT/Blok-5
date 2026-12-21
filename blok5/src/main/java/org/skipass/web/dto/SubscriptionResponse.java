package org.skipass.web.dto;

import org.skipass.model.CorporateSubscription;
import org.skipass.model.InstructorBooking;
import org.skipass.model.PromoCode;
import org.skipass.model.SkiPass;

import java.util.List;

/** Исходящий JSON: подписка вместе с итоговой ценой, опциями и промокодами. */
public record SubscriptionResponse(
        String email,
        String phone,
        String ownerName,
        String type,
        String planName,
        String tariff,
        double basePrice,
        int licensesCount,
        double balance,
        double totalPrice,
        List<OptionResponse> options,
        List<PromoResponse> promos) {

    public record OptionResponse(String name, double costPerHour, int hours, double totalCost) {
    }

    public record PromoResponse(String code, double discountPercent, String expirationDate) {
    }

    public static SubscriptionResponse from(SkiPass sub) {
        boolean corporate = sub instanceof CorporateSubscription;
        int licenses = corporate ? ((CorporateSubscription) sub).getActiveLicensesCount() : 1;
        return new SubscriptionResponse(
                sub.getEmail(),
                sub.getPhone(),
                sub.getOwnerName(),
                corporate ? "CORPORATE" : "USER",
                sub.getName(),
                sub.getTariff(),
                sub.getBasePrice(),
                licenses,
                sub.getBalance(),
                sub.calculateBillingPrice(),
                sub.getInstructorBookings().stream().map(SubscriptionResponse::toOption).toList(),
                sub.getAppliedPromos().stream().map(SubscriptionResponse::toPromo).toList());
    }

    private static OptionResponse toOption(InstructorBooking booking) {
        return new OptionResponse(booking.getInstructor().getName(), booking.getInstructor().getCost(),
                booking.getHours(), booking.getTotalCost());
    }

    private static PromoResponse toPromo(PromoCode promo) {
        return new PromoResponse(promo.getCode(), promo.getDiscountPercent(), promo.getExpirationDate().toString());
    }
}
