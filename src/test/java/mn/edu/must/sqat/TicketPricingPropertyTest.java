package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * finalPrice-ийн шинж чанарын (property-based) тестүүд: санамсаргүй хайлтаар шалгана.
 *
 * <p>Seed тогтмол тул ажиллуулалт бүр ижил оролтуудыг үүсгэж, унасан тохиолдол давтагдана.</p>
 */
class TicketPricingPropertyTest {

    private static final long SEED = 313L;
    private static final int TRIES = 10_000;
    private static final int GROUP_THRESHOLD = 10;

    private final TicketPricing tp = new TicketPricing();
    private Random random;

    @BeforeEach
    void resetRandom() {
        random = new Random(SEED);
    }

    @Test
    @DisplayName("P1: үнэ хэзээ ч сөрөг биш")
    void priceIsNeverNegative() {
        for (int i = 0; i < TRIES; i++) {
            int age = anyAge();
            boolean weekend = random.nextBoolean();
            int groupSize = 1 + random.nextInt(Integer.MAX_VALUE);
            int price = tp.finalPrice(age, weekend, groupSize);
            assertTrue(price >= 0, () -> describe(age, weekend, groupSize) + " = " + price);
        }
    }

    @Test
    @DisplayName("P2: бүлгийн хөнгөлөлттэй үнэ хөнгөлөлтгүйгээс их биш")
    void groupPriceIsNotHigher() {
        for (int i = 0; i < TRIES; i++) {
            int age = anyAge();
            boolean weekend = random.nextBoolean();
            int small = smallGroup();
            int large = GROUP_THRESHOLD + random.nextInt(1000);
            assertTrue(tp.finalPrice(age, weekend, large) <= tp.finalPrice(age, weekend, small),
                () -> describe(age, weekend, large) + " > " + describe(age, weekend, small));
        }
    }

    @Test
    @DisplayName("P3: амралтын өдрийн үнэ энгийн өдрийнхөөс бага биш")
    void weekendPriceIsNotLower() {
        for (int i = 0; i < TRIES; i++) {
            int age = anyAge();
            int groupSize = 1 + random.nextInt(1000);
            assertTrue(tp.finalPrice(age, true, groupSize) >= tp.finalPrice(age, false, groupSize),
                () -> describe(age, true, groupSize) + " < " + describe(age, false, groupSize));
        }
    }

    @Test
    @DisplayName("P4: хөнгөлөлтгүй үед амралтын өдөр : энгийн өдөр = яг 6 : 5 (+20%)")
    void weekendToWeekdayRatioIsExact() {
        for (int i = 0; i < TRIES; i++) {
            int age = anyAge();
            int groupSize = smallGroup();
            assertEquals(6 * tp.finalPrice(age, false, groupSize), 5 * tp.finalPrice(age, true, groupSize),
                () -> describe(age, true, groupSize));
        }
    }

    private int anyAge() {
        return random.nextInt(121);
    }

    private int smallGroup() {
        return 1 + random.nextInt(GROUP_THRESHOLD - 1);
    }

    private static String describe(int age, boolean weekend, int groupSize) {
        return "finalPrice(" + age + ", " + weekend + ", " + groupSize + ")";
    }
}
