package cn.edu.zyk.gamepal.common;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

/** 订单号生成器：GP + yyyyMMddHHmmss + 3 位随机数。 */
public final class OrderNoGenerator {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final Random RAND = new Random();

    private OrderNoGenerator() {}

    public static synchronized String next() {
        String datePart = LocalDateTime.now().format(FMT);
        int rand = 100 + RAND.nextInt(900);
        return "GP" + datePart + rand;
    }
}
