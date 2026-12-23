/*
 * Copyright 2025 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import buildinfo.BuildInfo.scalaVersion
import sbt.*

object AppDependencies {
  val bootstrapVersion = "10.10.0"
  val pekkoVersion = "1.7.1"
  val mongoVersion = "2.15.0"

  val compile: Seq[ModuleID] = Seq(
    "com.github.java-json-tools"   %  "json-schema-validator"     % "2.2.14" exclude("org.mozilla", "rhino"),
    "org.mozilla"                  %  "rhino"                     % "1.9.3",
    "uk.gov.hmrc.mongo"            %% "hmrc-mongo-play-30"        % mongoVersion,
    "uk.gov.hmrc"                  %% "bootstrap-backend-play-30" % bootstrapVersion,
    "org.scala-lang.modules"       %% "scala-xml"                 % "2.5.0",
    // lucidchart is not available for Scala 3
    ("com.lucidchart"               %% "xtract"                    % "2.3.0").cross(CrossVersion.for3Use2_13)
      .exclude("org.scala-lang.modules", "scala-xml_2.13")
      .exclude("org.scala-lang.modules", "scala-collection-compat_2.13"),
    "org.apache.groovy"             %  "groovy"                   % "6.0.2",
    "com.fasterxml.jackson.module" %% "jackson-module-scala"      % "2.23.1",
    "org.scala-lang.modules"       %% "scala-collection-compat"   % "2.14.0"
  )

  val test: Seq[ModuleID] = Seq(
    "uk.gov.hmrc"            %% "bootstrap-test-play-30"      % bootstrapVersion,
    "uk.gov.hmrc.mongo"      %% "hmrc-mongo-test-play-30"     % mongoVersion,
    "org.scalamock"          %% "scalamock"                   % "7.5.5",
    "org.scalacheck"         %% "scalacheck"                  % "1.20.0",
    "org.mockito"            %  "mockito-core"                % "5.25.0",
    "org.mockito"            %% "mockito-scala"               % "2.2.5",
    "com.github.pjfanning"   %% "pekko-mock-scheduler"        % "0.6.0",
    "org.apache.pekko"       %% "pekko-testkit"               % pekkoVersion,
    "org.apache.pekko"       %% "pekko-actor-typed"           % pekkoVersion,
    "org.apache.pekko"       %% "pekko-slf4j"                 % pekkoVersion,
    "org.apache.pekko"       %% "pekko-protobuf-v3"           % pekkoVersion,
    "org.apache.pekko"       %% "pekko-stream"                % pekkoVersion,
    "org.apache.pekko"       %% "pekko-serialization-jackson" % pekkoVersion
  ).map(_ % Test)

  val itDependencies: Seq[ModuleID] = Seq()
}
