package com.slc.incd.common;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TimeUtilityTest {

    // computeAge

    @Test
    void computeAge_fullYearElapsed_returnsCorrectAge() {
        assertThat(TimeUtility.computeAge("19900101", "20260101")).isEqualTo(36);
    }

    @Test
    void computeAge_birthdayNotYetReachedInYear_returnsOneLess() {
        // born June 1 but end date is January 1 — birthday hasn't passed yet
        assertThat(TimeUtility.computeAge("19900601", "20260101")).isEqualTo(35);
    }

    // computeAgeYMD

    @Test
    void computeAgeYMD_yearType_returnsYearDifference() {
        assertThat(TimeUtility.computeAgeYMD("19900101", "20260101", TimeUtility.AGE_YEAR))
                .isEqualTo(36);
    }

    @Test
    void computeAgeYMD_monthType_returnsTotalMonthDifference() {
        assertThat(TimeUtility.computeAgeYMD("20250101", "20260101", TimeUtility.AGE_MONTH))
                .isEqualTo(12);
    }

    @Test
    void computeAgeYMD_dayType_sameDateReturnsZero() {
        assertThat(TimeUtility.computeAgeYMD("20260101", "20260101", TimeUtility.AGE_DAY))
                .isEqualTo(0);
    }

    // compare2Date

    @Test
    void compare2Date_sameDateReturnsZero() {
        assertThat(TimeUtility.compare2Date("20260101", "20260101")).isEqualTo(0);
    }

    @Test
    void compare2Date_oneDayApart() {
        assertThat(TimeUtility.compare2Date("20260101", "20260102")).isEqualTo(1);
    }

    // diffTwoDays

    @Test
    void diffTwoDays_dayUnit_tenDays() {
        assertThat(TimeUtility.diffTwoDays("20260101", "000000", "20260111", "000000", "D"))
                .isEqualTo(10);
    }

    @Test
    void diffTwoDays_firstAfterSecond_returnsMinusOne() {
        assertThat(TimeUtility.diffTwoDays("20260110", "000000", "20260101", "000000", "D"))
                .isEqualTo(-1);
    }

    @Test
    void diffTwoDays_hourUnit() {
        assertThat(TimeUtility.diffTwoDays("20260101", "000000", "20260101", "020000", "H"))
                .isEqualTo(2);
    }

    // changeDateFormat

    @Test
    void changeDateFormat_eightDigitsWithSlash() {
        assertThat(TimeUtility.changeDateFormat("20260101", "/")).isEqualTo("2026/01/01");
    }

    @Test
    void changeDateFormat_eightDigitsWithDash() {
        assertThat(TimeUtility.changeDateFormat("20260101", "-")).isEqualTo("2026-01-01");
    }

    // changeDateToString

    @Test
    void changeDateToString_eightDigits() {
        assertThat(TimeUtility.changeDateToString("20260101")).isEqualTo("2026/01/01");
    }

    @Test
    void changeDateToString_sevenDigits() {
        assertThat(TimeUtility.changeDateToString("1150101")).isEqualTo("115/01/01");
    }

    // changeTimeFormat

    @Test
    void changeTimeFormat_sixDigitsWithColon() {
        assertThat(TimeUtility.changeTimeFormat("123456", ":")).isEqualTo("12:34:56");
    }

    @Test
    void changeTimeFormat_fourDigitsWithColon() {
        assertThat(TimeUtility.changeTimeFormat("1234", ":")).isEqualTo("12:34");
    }

    // transformDate

    @Test
    void transformDate_slashSeparator() {
        assertThat(TimeUtility.transformDate("2026/01/01")).isEqualTo("20260101");
    }

    @Test
    void transformDate_dashSeparator() {
        assertThat(TimeUtility.transformDate("2026-01-01")).isEqualTo("20260101");
    }

    @Test
    void transformDate_noSeparator_returnsSame() {
        assertThat(TimeUtility.transformDate("20260101")).isEqualTo("20260101");
    }

    // appendZero

    @Test
    void appendZero_padsSingleDigit() {
        assertThat(TimeUtility.appendZero("5", 3)).isEqualTo("005");
    }

    @Test
    void appendZero_alreadyFullLength_returnsUnchanged() {
        assertThat(TimeUtility.appendZero("123", 3)).isEqualTo("123");
    }

    // addDay

    @Test
    void addDay_addPositiveDays() {
        assertThat(TimeUtility.addDay("20260101", 10)).isEqualTo("20260111");
    }

    @Test
    void addDay_crossMonthBoundary() {
        assertThat(TimeUtility.addDay("20260131", 1)).isEqualTo("20260201");
    }
}
