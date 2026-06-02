package com.slc.incd.common;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ToolkitTest {

    // isValidTaiwanId

    @Test
    void isValidTaiwanId_validId_returnsTrue() {
        // A123456789: checksum sum=130, 130%10=0 → valid
        assertThat(Toolkit.isValidTaiwanId("A123456789")).isTrue();
    }

    @Test
    void isValidTaiwanId_wrongCheckDigit_returnsFalse() {
        // A123456780: checksum sum=121, 121%10=1 → invalid
        assertThat(Toolkit.isValidTaiwanId("A123456780")).isFalse();
    }

    @Test
    void isValidTaiwanId_null_returnsFalse() {
        assertThat(Toolkit.isValidTaiwanId(null)).isFalse();
    }

    @Test
    void isValidTaiwanId_wrongLength_returnsFalse() {
        assertThat(Toolkit.isValidTaiwanId("A12345678")).isFalse();
    }

    @Test
    void isValidTaiwanId_secondDigitNotAllowed_returnsFalse() {
        // second digit must be 1, 2, 8, or 9 — 3 is invalid
        assertThat(Toolkit.isValidTaiwanId("A323456789")).isFalse();
    }

    @Test
    void isValidTaiwanId_lowercaseFirstLetter_normalizedAndValid() {
        // method calls toUpperCase() first, so lowercase initial is accepted
        assertThat(Toolkit.isValidTaiwanId("a123456789")).isTrue();
    }

    @Test
    void isValidTaiwanId_withLettersInDigitPart_returnsFalse() {
        assertThat(Toolkit.isValidTaiwanId("A12345678X")).isFalse();
    }

    // appendZero

    @Test
    void appendZero_padsTwoZeros() {
        assertThat(Toolkit.appendZero("5", 3)).isEqualTo("005");
    }

    @Test
    void appendZero_alreadyTargetLength_returnsUnchanged() {
        assertThat(Toolkit.appendZero("123", 3)).isEqualTo("123");
    }

    @Test
    void appendZero_longerThanTarget_returnsOriginal() {
        assertThat(Toolkit.appendZero("12345", 3)).isEqualTo("12345");
    }
}
