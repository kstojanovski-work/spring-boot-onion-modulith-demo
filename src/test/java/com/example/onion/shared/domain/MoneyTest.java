package com.example.onion.shared.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void normalizesAmountsToTwoDecimalPlaces() {
        var money = new Money(new BigDecimal("10.555"), Currency.getInstance("EUR"));

        assertThat(money.amount()).isEqualByComparingTo("10.56");
    }

    @Test
    void addsMoneyInTheSameCurrency() {
        var total = Money.eur("10.25").add(Money.eur("2.75"));

        assertThat(total.amount()).isEqualByComparingTo("13.00");
        assertThat(total.currency()).isEqualTo(Currency.getInstance("EUR"));
    }

    @Test
    void rejectsAddingDifferentCurrencies() {
        var euros = Money.eur("10.00");
        var dollars = new Money(new BigDecimal("5.00"), Currency.getInstance("USD"));

        assertThatThrownBy(() -> euros.add(dollars))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Cannot add money in different currencies");
    }

    @Test
    void rejectsNonPositiveMultiplicationFactors() {
        assertThatThrownBy(() -> Money.eur("10.00").multiply(0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("factor must be greater than zero");
    }
}
