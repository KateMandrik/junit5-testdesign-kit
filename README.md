# JUnit 5 Test Design Kit

[![JitPack](https://jitpack.io/v/KateMandrik/junit5-testdesign-kit.svg)](https://jitpack.io/#KateMandrik/junit5-testdesign-kit)

Ready-to-use JUnit 5 `@ArgumentsSource` annotations for classical ISTQB test-design techniques:

- **Boundary Value Analysis** — `@BoundarySource`, `@DecimalBoundarySource`
- **Equivalence Partitioning** — `@StringEquivalenceSource`
- **Pairwise / All-Pairs Testing** — `@PairwiseSource`
- **Decision Table Testing** — `@DecisionTableSource`

The library targets **Java 17+** and depends only on `org.junit.jupiter:junit-jupiter-params`.

## Installation

### JitPack

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependency>
    <groupId>com.github.KateMandrik</groupId>
    <artifactId>junit5-testdesign-kit</artifactId>
    <version>1.0.0</version>
</dependency>
```

Gradle:

```groovy
repositories {
    maven { url 'https://jitpack.io' }
}

dependencies {
    testImplementation 'com.github.KateMandrik:junit5-testdesign-kit:1.0.0'
}
```

JitPack builds the tagged GitHub release with Java 17 and publishes the main JAR together with sources and Javadoc.

### Local coordinates

```xml
<dependency>
    <groupId>io.github.testdesign</groupId>
    <artifactId>junit5-testdesign-kit</artifactId>
    <version>1.0.0</version>
</dependency>
```

Every annotation is used together with `@ParameterizedTest`.

## `@BoundarySource` — Boundary Value Analysis

Six-point BVA is the default: `min - 1`, `min`, `min + 1`, `max - 1`, `max`, `max + 1`.
Set `sixPoint = false` for four-point BVA: `min - 1`, `min`, `max`, `max + 1`.

The provider reads the first parameter type through `ParameterContext` and converts each point to `int`, `Integer`, `long`, `Long`, `double`, `Double`, `BigDecimal`, or `String`.

```java
@ParameterizedTest
@BoundarySource(min = 18, max = 65)
void ageIsAcceptedOnAndInsideBounds(int age) {
    assertTrue(age >= 17 && age <= 66);
}

@ParameterizedTest
@BoundarySource(min = 1, max = 100, sixPoint = false, includeNull = true)
void optionalScore(Integer score) {
    // 0, 1, 100, 101, null
}
```

### `@DecimalBoundarySource`

Use decimal strings when the step is not `1`, for example money or percentages:

```java
@ParameterizedTest
@DecimalBoundarySource(min = "0.00", max = "100.00", step = "0.01")
void invoiceAmount(BigDecimal amount) {
    // -0.01, 0.00, 0.01, 99.99, 100.00, 100.01
}
```

## `@StringEquivalenceSource` — Equivalence Partitioning

Generates structured positive and negative string partitions:

- `null`, `""`, `"   "`
- valid strings of minimum, medium, and maximum length
- invalid boundary lengths (`minLength - 1`, `maxLength + 1`)
- typical valid and invalid values for `EMAIL`, `PHONE`, `NUMERIC`, and `ALPHANUMERIC`

The test may accept either `(String value)` or `(String value, boolean isValid, String caseDescription)`.

```java
@ParameterizedTest
@StringEquivalenceSource(minLength = 6, maxLength = 64, preset = "EMAIL")
void email(String value, boolean isValid, String caseDescription) {
    boolean actual = value != null && value.matches("^[^@]+@[^@]+\\.[^@]+$")
            && value.length() >= 6 && value.length() <= 64;
    assertEquals(isValid, actual, caseDescription);
}

@ParameterizedTest
@StringEquivalenceSource(includeSecurityPayloads = true)
void username(String value) {
    // also receives quotes, <script>, SQL fragments, and emoji payloads
}
```

Supported presets: `DEFAULT`, `EMAIL`, `PHONE`, `NUMERIC`, `ALPHANUMERIC`.

## `@PairwiseSource` — Pairwise Testing

Declare one `@Factor` per test-method parameter. `PairwiseGenerator` builds a compact suite that still covers **100% of pairs** between any two factors.

```java
@ParameterizedTest
@PairwiseSource({
    @Factor({"Chrome", "Firefox", "Safari", "Edge"}),
    @Factor({"Windows", "macOS", "Linux"}),
    @Factor({"GUEST", "USER", "ADMIN"})
})
void loginMatrix(String browser, String os, Role role) {
    // 4 x 3 x 3 = 36 Cartesian rows collapse to a pairwise suite
}
```

Factor strings are converted to `String`, `int`, `long`, `boolean`, `Enum`, and `BigDecimal`.

## `@DecisionTableSource` — Decision Table Testing

Describe conditions and the expected result directly above the test. `*` means “don't care” and expands to both `true` and `false`. The token after `->` is converted to the last parameter type (`boolean`, `String`, `Enum`, or `int`).

```java
@ParameterizedTest
@DecisionTableSource({
    "true, true -> APPROVED",
    "true, false -> MANUAL_REVIEW",
    "false, * -> REJECTED"
})
void loanDecision(boolean employed, boolean creditOk, Decision expected) {
    assertEquals(expected, service.decide(employed, creditOk));
}
```

`"false, * -> REJECTED"` becomes two rows: `(false, true)` and `(false, false)`.

## Build

```bash
mvn test
mvn package
```

`mvn package` attaches the sources JAR and the Javadoc JAR required by JitPack.

## Requirements

- Java 17 or newer
- JUnit Jupiter 5.10 or newer
