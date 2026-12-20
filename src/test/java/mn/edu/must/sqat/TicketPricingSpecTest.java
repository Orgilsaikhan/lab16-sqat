package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Спецификациас (TicketPricing-ийн Javadoc) гаргасан EP/BVA тестүүд.
 *
 * <p>Тохиолдол бүрийн ID (T1-T29) нь test-design.md-ийн тестийн төлөвлөгөөний мөр.
 * Хүлээгдэх утгыг кодоос биш, спецификациас тооцсон.</p>
 */
class TicketPricingSpecTest {

    private final TicketPricing tp = new TicketPricing();

    @ParameterizedTest(name = "{0}: basePrice({1}) = {2}")
    @DisplayName("basePrice: ангиудын зааг утгууд")
    @CsvSource({
        "T3,  0,   0",
        "T4,  5,   0",
        "T5,  6,   5000",
        "T6,  17,  5000",
        "T7,  18,  10000",
        "T8,  64,  10000",
        "T9,  65,  4000",
        "T10, 120, 4000"
    })
    void basePriceAtBoundaries(String id, int age, int expected) {
        assertEquals(expected, tp.basePrice(age), id);
    }

    @ParameterizedTest(name = "basePrice({0}) -> IllegalArgumentException")
    @DisplayName("basePrice: 0-120-оос гадуур нас (T1, T2, T11, T12)")
    @ValueSource(ints = {Integer.MIN_VALUE, -1, 121, Integer.MAX_VALUE})
    void basePriceOutOfRangeThrows(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age));
    }

    @ParameterizedTest(name = "{0}: finalPrice({1}, true, 1) = {2}")
    @DisplayName("finalPrice: амралтын өдөр суурь үнэ + яг 20%")
    @CsvSource({
        "T13, 3,  0",
        "T14, 12, 6000",
        "T15, 30, 12000",
        "T16, 70, 4800"
    })
    void weekendSurchargeIsTwentyPercent(String id, int age, int expected) {
        assertEquals(expected, tp.finalPrice(age, true, 1), id);
    }

    @ParameterizedTest(name = "{0}: finalPrice(30, false, {1}) = {2}")
    @DisplayName("finalPrice: бүлгийн хөнгөлөлтийн зааг 9/10")
    @CsvSource({
        "T17, 1,  10000",
        "T18, 9,  10000",
        "T19, 10, 8500",
        "T20, 11, 8500"
    })
    void groupDiscountAtBoundaries(String id, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(30, false, groupSize), id);
    }

    @ParameterizedTest(name = "{0}: finalPrice({1}, true, {2}) = {3}")
    @DisplayName("finalPrice: нэмэгдэл + хөнгөлөлт хослол (хөнгөлөлт нэмэгдлийн дараа)")
    @CsvSource({
        "T21, 30, 9,  12000",
        "T22, 12, 10, 5100",
        "T23, 30, 10, 10200",
        "T24, 70, 10, 4080"
    })
    void weekendThenGroupDiscount(String id, int age, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, true, groupSize), id);
    }

    @ParameterizedTest(name = "{0}: finalPrice({1}, false, {2}) -> IllegalArgumentException")
    @DisplayName("finalPrice: хүчингүй groupSize эсвэл нас")
    @CsvSource({
        "T25, 30,  -2147483648",
        "T26, 30,  -1",
        "T27, 30,  0",
        "T28, -1,  1",
        "T29, 121, 1"
    })
    void finalPriceInvalidInputThrows(String id, int age, int groupSize) {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(age, false, groupSize), id);
    }
}
