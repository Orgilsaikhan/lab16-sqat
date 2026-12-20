# Лаб 16 - B222270044 - Г. Оргилсайхан

**Сэдэв:** Эцсийн нэгтгэсэн даалгавар — кино театрын тасалбарын үнийн логик `TicketPricing` (F.CSA313, 2026)

```
$ java -version
openjdk version "25.0.5.1" 2026-11-17
OpenJDK Runtime Environment (build 25.0.5.1+2-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 25.0.5.1+2-1-26.04.1-Ubuntu, mixed mode, sharing)

$ mvn -version
Apache Maven 3.9.12
Maven home: /usr/share/maven
Java version: 25.0.5.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-25-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "7.0.0-48-generic", arch: "amd64", family: "unix"
```

## Тест дизайн

EP ангиуд, BVA зааг утгууд, 29 мөртэй тестийн төлөвлөгөө: [`test-design.md`](test-design.md). Тестүүдээс өмнө тусдаа commit-оор орсон.

## Олдсон алдаанууд

Засаагүй код дээр `mvn -B test`: 37 тестээс **9 унасан** (`results/mvn-test-red.txt`). Унасан 9 тест кодын **3 өөр байрлалыг** заана.

| № | Мөр / код (starter) | Спецификаци юу гэдэг | Тест яаж барив | Төрөл |
|---|---|---|---|---|
| 1 | `TicketPricing.java:36` — `if (age <= 6)` | 0-5 нас үнэгүй, 6-17 нас 5000 | `basePriceAtBoundaries` `T5 ==> expected: <5000> but was: <0>` | Зааг (5/6) |
| 2 | `TicketPricing.java:42` — `if (age > 65)` | 65-120 нас 4000 | `basePriceAtBoundaries` `T9 ==> expected: <4000> but was: <10000>` | Зааг (64/65) |
| 3 | `TicketPricing.java:55` — `price + price / 20` | Амралтын өдөр +20%, код +5% нэмдэг | `weekendSurchargeIsTwentyPercent` `T15 ==> expected: <12000> but was: <10500>`; мөн T14, T16, T21-T24 | Тогтмол (20% ≠ 1/20) |

3-р алдаа ганцаараа 7 тестийг унагаасан: T14, T15, T16 (зөвхөн нэмэгдэл) болон T21, T22, T23, T24 (нэмэгдэл бүхий хослолууд).
