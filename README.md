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

## Товч үр дүн

| Үзүүлэлт | Утга | Нотолгоо |
|---|---|---|
| Starter | 8 тест ногоон, мөрийн хамралт 18/18 (100%) | `results/mvn-verify-start.txt`, `results/jacoco-start.csv` |
| Starter-ийн mutation score | 31 мутантаас 23 үхсэн (74%) | `results/pit-start.txt` |
| Спецификацийн тестүүд | 37 тестээс 9 унасан → **3 алдаа** | `results/mvn-test-red.txt` |
| Засварын дараа | 37/37 ногоон, хамралтын хаалга биелсэн | `results/mvn-verify-fixed.txt` |
| Mutation score, PR #2-ын өмнө | 31/31 (100%) | `results/pit-before.txt` |
| Mutation score, PR #2-ын дараа | 31/31 (100%) | `results/pit-after.txt` |
| Эцсийн тестийн тоо | 41 (8 starter + 29 спецификаци + 4 шинж чанар) | `results/mvn-verify-pr2.txt` |

## Хэсэг 1: Тест дизайн

EP ангиуд, BVA зааг утгууд, 29 мөртэй тестийн төлөвлөгөө: [`test-design.md`](test-design.md). Тестүүдээс өмнө тусдаа commit-оор орсон: дизайн `0df6c78`, тестүүд `7c4ea66`.

## Хэсэг 2: Хамгаалагдсан main

Ruleset `main-protection`, Target: `main`, Enforcement: Active, Bypass list хоосон:

- Require a pull request before merging — Required approvals: 0 (ганцаарчилсан ажил)
- Require status checks to pass — `build`, Require branches to be up to date
- Block force pushes

main руу шууд push хийхэд татгалзсан (`results/direct-push-rejected.txt`):

```
remote: error: GH013: Repository rule violations found for refs/heads/main.
remote: - Changes must be made through a pull request.
remote: - Required status check "build" is expected.
 ! [remote rejected] main -> main (push declined due to repository rule violations)
```

## Хэсэг 3: PR #1 — тестүүд алдааг илчилнэ

[PR #1](https://github.com/Orgilsaikhan/lab16-sqat/pull/1). Засаагүй код дээр `mvn -B test`: 37 тестээс **9 унасан**. Унасан 9 тест кодын **3 өөр байрлалыг** заана.

| № | Мөр / код (starter) | Спецификаци юу гэдэг | Тест яаж барив | Төрөл | Засвар |
|---|---|---|---|---|---|
| 1 | `TicketPricing.java:36` — `if (age <= 6)` | 0-5 нас үнэгүй, 6-17 нас 5000 | `basePriceAtBoundaries`: `T5 ==> expected: <5000> but was: <0>` | Зааг (5/6) | `age <= 5` — `48baecd` |
| 2 | `TicketPricing.java:42` — `if (age > 65)` | 65-120 нас 4000 | `basePriceAtBoundaries`: `T9 ==> expected: <4000> but was: <10000>` | Зааг (64/65) | `age >= 65` — `7ebea4f` |
| 3 | `TicketPricing.java:55` — `price + price / 20` | Амралтын өдөр +20%, код +5% нэмдэг | `weekendSurchargeIsTwentyPercent`: `T15 ==> expected: <12000> but was: <10500>`; мөн T14, T16, T21-T24 | Тогтмол (20% ≠ 1/20) | `price / 5` — `08b3dd5` |

3-р алдаа ганцаараа 7 тестийг унагаасан: T14, T15, T16 (зөвхөн нэмэгдэл) болон T21, T22, T23, T24 (нэмэгдэл бүхий хослолууд). Засварын commit бүр зөвхөн `src/main`-ийн нэг мөрийг өөрчилсөн. Улаан тест 9 → 8 → 7 → 0 болж буурсан.

CI-ийн түүх: тестийн commit `7c4ea66` дээр улаан, засварын дараах `08b3dd5` дээр ногоон.

### Review

PR #1-ийг `review-checklist.md`-ийн 6 чиглэлээр шалгаж бичсэн inline сэтгэгдлүүд:

| № | Олдвор | Checklist-ийн чиглэл | Хариу |
|---|---|---|---|
| 1 | Засварын дараа классын Javadoc-ийн «спецификациас ХЭД ХЭДЭН газар зөрдөг» анхааруулга худал болсон | 3. Уншигдах байдал | **Зассан** — PR #2, `8e403b5` |
| 2 | `price / 5` нь `int` хуваалт: суурь үнэ 5-д хуваагдахгүй болвол таслагдана | 1. Зөв байдал | **Няцаасан** — спецификаци бүхэл тооцоо шаардсан, одоогийн бүх үнэ үлдэгдэлгүй хуваагдана |
| 3 | Энгийн өдрийн бүлгийн хөнгөлөлтийг зөвхөн 30 настайгаар шалгасан | 2. Тестүүд | **Няцаасан** — хөнгөлөлт насны салбараас хамаардаггүй, T22, T24 бусад ангийг яг утгаар шалгана |

## Хэсэг 4: PR #2 — mutation score

[PR #2](https://github.com/Orgilsaikhan/lab16-sqat/pull/2).

| Хэмжилт | Код | Тестүүд | Generated | Killed | Score |
|---|---|---|---|---|---|
| `pit-start.txt` | алдаатай | starter 8 | 31 | 23 | 74% |
| `pit-starter-tests-fixed-code.txt` (хяналт) | зассан | starter 8 | 31 | 23 | 74% |
| `pit-before.txt` | зассан | 8 + 29 | 31 | 31 | 100% |
| `pit-after.txt` | зассан | 8 + 29 + 4 | 31 | 31 | 100% |

PR #2 эхлэхэд амьд мутант үлдээгүй байсан. Хяналтын мөр шалтгааныг нь харуулна: кодыг зассан ч starter-ийн тестүүдийн score 74%-аас хөдлөөгүй, харин спецификацийн 29 тест нэмэгдэхэд 100% болсон. Хяналтын хэмжилтэд амьд гарсан 8 мутант бүрийг PR #1-ийн тест алсан:

| Амьд мутант (зассан код, starter-ийн 8 тест) | Мөр | Алсан тест |
|---|---|---|
| `age < 0` → `age <= 0` | 33 | T3 (0 нас) |
| `age > 120` → `age >= 120` | 33 | T10 (120 нас) |
| `age > 120` → `false` | 33 | T11, T12 (121, `int`-ийн дээд) |
| `age <= 5` → `age < 5` | 36 | T4 (5 нас) |
| `age <= 17` → `age < 17` | 39 | T6 (17 нас) |
| `age >= 65` → `age > 65` | 42 | T9 (65 нас) |
| `price / 5` → `price * 5` | 55 | T14-T16, T21-T24 (яг хэмжээ) |
| `groupSize >= 10` → `true` | 57 | T17, T18 (1, 9 хүн) |

Starter-ийн алдаатай код дээр ч мөн адил 8 мутант амьд гарсан (`pit-start.txt`). Тэдгээрийн хоёр нь үнэндээ **зөв код** байсан: `age <= 6` → `age < 6` нь спецификацийн `age <= 5`-тай, `age > 65` → `age >= 65` нь спецификацитай яг таарна. 8 тест алдаатай ба зөв хувилбарыг ялгаж чадахгүй байсныг энэ шууд харуулна.

### Нэмэлт: property-based шинжүүд

`TicketPricingPropertyTest` нь `finalPrice`-ийг шинж бүрд 10 000 санамсаргүй оролтоор шалгана (seed 313).

| Шинж | Зассан код | Starter-ийн алдаатай код |
|---|---|---|
| P1: үнэ сөрөг биш | ногоон | ногоон |
| P2: бүлгийн хөнгөлөлттэй үнэ хөнгөлөлтгүйгээс их биш | ногоон | ногоон |
| P3: амралтын өдрийн үнэ энгийн өдрийнхөөс бага биш | ногоон | ногоон |
| P4: амралтын : энгийн өдрийн үнэ = яг 6 : 5 | ногоон | **улаан** |

Алдаатай код дээр зөвхөн P4 унаж 3-р алдааг барьсан (`results/property-on-buggy-code.txt`). 1, 2-р алдааг аль ч шинж бариагүй. P1-P3 нь үнийн чиглэлийг л хэлдэг тул «6 нас үнэгүй» гэсэн буруу үнэ тэдний хувьд бүрэн зөвшөөрөгдөнө. P4 яг харьцааг шаарддаг учраас л тогтмолын алдааг олсон. Санамсаргүй 10 000 оролт 6, 65 насыг олон удаа дайрсан ч суурь үнийг мэдэх oracle байхгүй бол алдаа харагдахгүй.

## Дүгнэлт

EP/BVA техник 1, 2-р алдааг барьсан: хоёулаа ангийн яг ирмэг дээр (6, 65 нас) байсан тул ангийн дундын утга авсан ямар ч тест тэднийг олохгүй. 3-р алдааг зааг биш, яг хэмжээг шалгасан assertion барьсан: амралтын өдрийн үнэ 12000 байх ёстой гэж спецификациас тооцсон тул 10500 гарахад тест унасан. Starter-ийн 8 тест ногоон байсны шалтгаан хоёр: насны утгууд нь 3, 12, 30, 70 буюу заагаас хол, харин `weekendCostsMore` нь «нэмэгдсэн үү» гэдгийг л асуудаг тул 5%-ийн нэмэгдлийг 20%-ийнхтэй адил хүлээн авдаг. Мөрийн хамралт эхнээсээ 100% байсан нь алдаатай мөр бүр гүйцэтгэгдсэнийг л хэлдэг, үр дүн нь зөв эсэхийг хэлдэггүй. Mutation score 74% байсан нь тэр зөрүүг шууд тоогоор харуулсан бөгөөд амьд 8 мутант нь дараа нь нэмсэн зааг, хэмжээний тестүүдтэй нэг нэгээрээ таарсан. Хяналтын хэмжилтээс харахад код зассан нь score-ыг өсгөөгүй (74% хэвээр), зөвхөн тест сайжирсан нь өсгөсөн: mutation score тестийн чанарыг хэмждэг болохоос кодын зөвийг биш. Үүнээс нэг хязгаар гарна: PIT алдаатай код дээр ч 100% өгч болох тул үнэний эх сурвалж нь үргэлж спецификаци байх ёстой. Property-based шинжүүд 3 алдаанаас ганцыг нь барьсан нь ерөнхий шинж нь тодорхой жишээг орлохгүй, нөхдөг гэдгийг харуулсан. Бодит ажилд энэ урсгалыг дараах дарааллаар хэрэглэх нь зөв: шаардлагаас EP/BVA хүснэгт гаргах, улаан тестээр алдааг батлах, алдаа бүрийг тусдаа commit-оор засах, эцэст нь PIT-ээр сул газрыг хайх. Protected main ба CI нь энэ дарааллыг сахиулж, улаанаас ногоон болсон түүхийг хожим шалгах боломжтой үлдээсэн.

## Репо бүтэц

```
├── pom.xml, checkstyle.xml          # 3 хаалга + PIT
├── .github/workflows/ci.yml         # mvn -B verify, Temurin 17
├── test-design.md                   # EP, BVA, T1-T29 төлөвлөгөө
├── review-checklist.md
├── results/                         # бүх ажиллуулалтын текст гаралт
└── src/
    ├── main/.../TicketPricing.java
    └── test/.../TicketPricingTest.java          # starter-ийн 8 тест (регресс)
                 TicketPricingSpecTest.java      # T1-T29
                 TicketPricingPropertyTest.java  # P1-P4
```

## Ажиллуулах

```bash
mvn -B clean verify                                            # 3 хаалга
mvn -B test-compile org.pitest:pitest-maven:mutationCoverage   # target/pit-reports/index.html
```

Локал хэмжилтүүд OpenJDK 25 дээр (`maven.compiler.release` = 17), CI нь Temurin 17 дээр ажилласан.
