plugins {
  id("com.github.gmazzo.buildconfig") version "5.6.5"
}

val tablePrefix = providers.gradleProperty("courier.table.prefix").orElse("courier_").get()

require(Regex("[A-Za-z_][A-Za-z0-9_]*").matches(tablePrefix)) {
  "Invalid courier.table.prefix: '$tablePrefix'"
}

enum class CourierTable(val suffix: String) {
  STATION("station"),
  OUTBOX("outbox"),
  INBOX("inbox"),
  BACKFILL_JOB("backfill_job"),
  BACKFILL_JOB_STEP("backfill_job_step"),
  GATE("gate"),
}

buildConfig {
  packageName("com.srilakshmikanthanp.courier.spring")
  className("CourierTables")
  useJavaOutput()
  documentation.set("Names of the tables the library owns, generated from gradle.properties (courier.table.prefix).")
  CourierTable.entries.forEach { buildConfigField(it.name, tablePrefix + it.suffix) }
}

dependencies {
  api(project(":courier-core"))
  api("jakarta.persistence:jakarta.persistence-api:3.1.0")
  api("org.springframework.data:spring-data-jpa:3.4.5")

  testImplementation("org.hibernate.orm:hibernate-core:6.6.5.Final")
  testImplementation("org.springframework:spring-jdbc:6.2.8")
  testRuntimeOnly("com.h2database:h2:2.3.232")
}
