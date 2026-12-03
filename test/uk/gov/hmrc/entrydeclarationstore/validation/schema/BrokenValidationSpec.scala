/*
 * Copyright 2026 HM Revenue & Customs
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

package uk.gov.hmrc.entrydeclarationstore.validation.schema

import org.scalatest.Inside
import org.scalatest.matchers.should.Matchers.shouldBe
import org.scalatest.wordspec.AnyWordSpec
import play.api.libs.json.{JsValue, Json}
import uk.gov.hmrc.entrydeclarationstore.logging.LoggingContext
import uk.gov.hmrc.entrydeclarationstore.models.RawPayload
import uk.gov.hmrc.entrydeclarationstore.models.json.{DeclarationToJsonConverter, InputParameters}
import uk.gov.hmrc.entrydeclarationstore.utils.ResourceUtils

import java.time.Instant
import javax.xml.parsers.SAXParserFactory
import scala.xml.{Elem, XML}

class BrokenValidationSpec extends AnyWordSpec with Inside {

  implicit val lc: LoggingContext = LoggingContext("eori", "corrId", "subId")

  "should fail for invalid submission with xml having invalid cosignee in GoodsItems section" in {

    val factory = SAXParserFactory.newInstance()
    factory.setNamespaceAware(true)
    factory.setSchema(SchemaTypeE315New.schema)

    val saxParser = factory.newSAXParser()

    val resourceName       = "xmls/ShouldNotBeAccepted.xml"
    val xml: Elem          = XML.withSAXParser(saxParser) load ResourceUtils.url(resourceName)
    val rawXml: RawPayload = RawPayload(ResourceUtils.asByteArray(resourceName))

    val validator = new SchemaValidator()

    // check is XML is valid -> should fail, but passes!
    validator.validate(SchemaTypeE315New, rawXml) shouldBe SchemaValidationResult.Valid(xml)

    // ---------

    // if above XML is valid, mapping to JSON model and test against JSON schema should pass!
    // as below tests proof validation against the JSON schema fails, there is a bug in the XML parsing methods
    // these should be more strict for Traders (cp. trader definition in the JSON schema)
    val input: InputParameters = InputParameters(None,
      "a59874bd-9af8-4f78-a296-3c4a10c2ca21",
      "ZcczLQzpbHCJNU",
      Instant.parse("2026-04-24T14:39:21.731Z"))

    val declarationToJsonConverter = new DeclarationToJsonConverter
    val nonConformJson: JsValue = ResourceUtils.withInputStreamFor("jsons/ShouldNotBeAccepted.json")(Json.parse)

    // proof json is not conform to provided JSON schema
    inside(declarationToJsonConverter.validateJsonNew(nonConformJson)) {
      case Right(_) => fail("Validation should not pass!!" + nonConformJson)
      case Left(_)  => succeed
    }

    // mapping to NEW model (reduced data set) -> result in non-conform JSON
    inside(declarationToJsonConverter.convertToJsonNew(xml, input)) {
      case Right(ie315) =>
        inside(declarationToJsonConverter.validateJsonNew(ie315)) {
          case Right(_) => fail("Validation should not pass!!" + ie315)
          case Left(_)  => ie315 shouldBe nonConformJson
        }
      case Left(_) => fail()
    }

    // mapping to OLD model -> result in non-conform JSON
    inside(declarationToJsonConverter.convertToJson(xml, input)) {
      case Right(ie315) =>
        inside(declarationToJsonConverter.validateJson(ie315)) {
          case Right(_) => fail("Validation should not pass!!" + ie315)
          case Left(_)  => ie315 shouldBe nonConformJson
        }
      case Left(_) => fail()
    }
  }

}
