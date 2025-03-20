ThisBuild / version       := "0.10.0"
ThisBuild / versionScheme := Some("early-semver")
ThisBuild / organization  := "io.github.scottweaver"
ThisBuild / description   := "Provides ZIO ZLayer wrappers around Scala Testcontainers"
ThisBuild / homepage      := Some(url("https://github.com/scottweaver/testcontainers-for-zio"))
ThisBuild / startYear     := Some(2021)
ThisBuild / licenses      := List("Apache-2.0" -> new URL("http://www.apache.org/licenses/LICENSE-2.0.txt"))
ThisBuild / scmInfo := Some(
  ScmInfo(
    url("https://github.com/scottweaver/testcontainers-for-zio"),
    "scm:git@github.com:scottweaver/testcontainers-for-zio.git"
  )
)
ThisBuild / developers := List(
  Developer(
    id = "scottweaver",
    name = "Scott T Weaver",
    email = "scott.t.weaver@gmail.com",
    url = url("https://scottweaver.github.io/")
  )
)

lazy val root = project
  .in(file("."))
  .settings(
    name               := "testcontainers-for-zio",
    publish / skip     := true,
    crossScalaVersions := Nil
  )
  .aggregate(
    core,
    models,
    `db-migration-aspect-Zio2`,
    liquibaseAspect,
    mysqlZio2,
    postgresZio2,
    kafkaZio2,
    cassandraZio2,
    `cassandra-migration-aspect-Zio2`,
    solrZio2
    // docs
  )

Global / onChangedBuildSource := ReloadOnSourceChanges

val cassandraDriverVersion     = "4.17.0"
val zioVersion                 = "2.1.16"
val zioJsonVersion             = "0.7.39"
val zioPreludeVersion          = "1.0.0-RC39"
val zioMagicVersion            = "0.3.10"
val zioKafkaVersion            = "0.17.1"
val zio2KafkaVersion           = "2.11.0"
val zioHttpVersion             = "3.1.0"
val testcontainersScalaVersion = "0.43.0"
val mysqlConnnectorJVersion    = "8.0.33"
val postgresqlDriverVersion    = "42.7.5"
val slf4jVersion               = "1.7.36"
val logbackVersion             = "1.2.6"
val flywayVersion              = "8.1.0"
val cassandraMigrationsVersion = "2.5.0_v4"
val liquibaseVersion           = "4.31.1"
val nettyVersion               = "4.1.79.Final"

lazy val sharedSettings = Seq(
  libraryDependencies ++= Seq(
    "dev.zio" %% "zio" % zioVersion
  ),
  scalaVersion := "3.4.3"
)

lazy val core = project
  .in(file("modules/core"))
  .settings(
    name := "zillen",
    testSettings,
    sharedSettings,
    libraryDependencies ++= Seq(
      "dev.zio" %% "zio-prelude"                   % zioPreludeVersion,
      "dev.zio" %% "zio-json"                      % zioJsonVersion,
      "dev.zio" %% "zio-streams"                   % zioVersion,
      "io.netty" % "netty-codec-http"              % nettyVersion,
      "io.netty" % "netty-handler"                 % nettyVersion,
      "io.netty" % "netty-transport-native-epoll"  % nettyVersion classifier "linux-x86_64",
      "io.netty" % "netty-transport-native-kqueue" % nettyVersion classifier "osx-x86_64",
      "io.netty" % "netty-transport-native-kqueue" % nettyVersion classifier "osx-aarch_64"
    )
  )

lazy val models = project
  .in(file("modules/models"))
  .settings(
    name := "zio-testcontainers-models",
    sharedSettings
  )

lazy val `db-migration-aspect-Zio2` = project
  .in(file("modules/db-migration-aspect-zio-2.0"))
  .settings(
    testSettings,
    name := "zio-2.0-db-migration-aspect",
    sharedSettings,
    libraryDependencies ++= Seq(
      "dev.zio"     %% "zio-test"    % zioVersion,
      "org.flywaydb" % "flyway-core" % flywayVersion
    )
  )
  .dependsOn(models, mysqlZio2 % "test->test")

lazy val liquibaseAspect = project
  .in(file("modules/zio-2.0-liquibase-aspect"))
  .settings(
    testSettings,
    name := "zio-2.0-liquibase-aspect",
    sharedSettings,
    libraryDependencies ++= Seq(
      "org.liquibase" % "liquibase-core" % liquibaseVersion
    )
  )
  .dependsOn(models, postgresZio2 % "test->test")

lazy val mysqlZio2 =
  project
    .in(file("modules/mysql-zio-2.0"))
    .settings(
      testcontainersScalaSettings,
      name := "zio-2.0-testcontainers-mysql",
      sharedSettings,
      libraryDependencies ++= Seq(
        "com.dimafeng" %% "testcontainers-scala-mysql" % testcontainersScalaVersion,
        "mysql"         % "mysql-connector-java"       % mysqlConnnectorJVersion
      )
    )
    .dependsOn(models)

lazy val postgresZio2 =
  project
    .in(file("modules/postgresql-zio-2.0"))
    .settings(
      testcontainersScalaSettings,
      name := "zio-2.0-testcontainers-postgresql",
      sharedSettings,
      libraryDependencies ++= Seq(
        "com.dimafeng"  %% "testcontainers-scala-postgresql" % testcontainersScalaVersion,
        "org.postgresql" % "postgresql"                      % postgresqlDriverVersion
      )
    )
    .dependsOn(models, core)

lazy val kafkaZio2 =
  project
    .in(file("modules/kafka-zio-2.0"))
    .settings(
      testcontainersScalaSettings,
      name := "zio-2.0-testcontainers-kafka",
      sharedSettings,
      libraryDependencies ++= Seq(
        "dev.zio"      %% "zio-kafka"                  % zio2KafkaVersion,
        "com.dimafeng" %% "testcontainers-scala-kafka" % testcontainersScalaVersion
      )
    )

lazy val `cassandra-migration-aspect-Zio2` = project
  .in(file("modules/cassandra-migration-aspect-zio-2.0"))
  .settings(
    testSettings,
    name := "zio-2.0-cassandra-migration-aspect",
    sharedSettings,
    libraryDependencies ++= Seq(
      "dev.zio"               %% "zio-test"            % zioVersion,
      "org.cognitor.cassandra" % "cassandra-migration" % cassandraMigrationsVersion,
      "com.datastax.oss"       % "java-driver-core"    % cassandraDriverVersion
    )
  )
  .dependsOn(cassandraZio2 % "test->test")

lazy val cassandraZio2 =
  project
    .in(file("modules/cassandra-zio-2.0"))
    .settings(
      testcontainersScalaSettings,
      name := "zio-2.0-testcontainers-cassandra",
      sharedSettings,
      libraryDependencies ++= Seq(
        "com.dimafeng"    %% "testcontainers-scala-cassandra" % testcontainersScalaVersion,
        "com.datastax.oss" % "java-driver-core"               % cassandraDriverVersion
      )
    )

lazy val solrZio2 =
  project
    .in(file("modules/solr-zio-2.0"))
    .settings(
      testcontainersScalaSettings,
      name := "zio-2.0-testcontainers-solr",
      sharedSettings,
      libraryDependencies ++= Seq(
        "com.dimafeng" %% "testcontainers-scala-solr" % testcontainersScalaVersion,
        "dev.zio"      %% "zio-http"                  % zioHttpVersion % Test
      )
    )

def testSettings: Seq[Setting[_]] = Seq(
  Test / fork := true,
  libraryDependencies ++= Seq(
    "dev.zio" %% "zio-test"     % zioVersion % Test,
    "dev.zio" %% "zio-test-sbt" % zioVersion % Test
  ),
  testFrameworks += new TestFramework("zio.test.sbt.ZTestFramework")
)

def testcontainersScalaSettings =
  testSettings ++ Seq(
    // Prevent slf4j 2.x from ruining EVERYTHING :(
    dependencyOverrides ++= Seq(
      "org.slf4j" % "slf4j-api" % slf4jVersion
    ),
    libraryDependencies ++= Seq(
      "com.dimafeng"  %% "testcontainers-scala-core" % testcontainersScalaVersion,
      "org.slf4j"      % "slf4j-api"                 % slf4jVersion,
      "ch.qos.logback" % "logback-classic"           % logbackVersion % Test
    )
  )
