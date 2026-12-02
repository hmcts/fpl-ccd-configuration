package uk.gov.hmcts.reform.fpl.json.deserializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import uk.gov.hmcts.reform.fpl.enums.JudgeType;
import uk.gov.hmcts.reform.fpl.enums.LanguageTranslationRequirement;
import uk.gov.hmcts.reform.fpl.enums.ManageDocumentAction;
import uk.gov.hmcts.reform.fpl.enums.YesNo;
import uk.gov.hmcts.reform.fpl.model.CaseData;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class CaseDataDeserializerTest {

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Test
    void shouldDeserializeAllJsonUnwrappedFieldsProperly() throws Exception {
        String json = """
            {
              "judgeType":"SALARIED_JUDGE",
              "judicialUser":{"idamId":"1234-4567-8912","personalCode":"1234"},
              "manageDocumentAction":"UPLOAD_DOCUMENTS",
              "submittedForm":{"document_filename":"app.pdf","document_binary_url":"testUrl"},
              "submittedFormTranslationRequirements":"ENGLISH_TO_WELSH",
              "noticeOfChangeAnswers0":{"respondentFirstName":"Joe","respondentLastName":"Bloggs"},
              "respondentPolicy0":{
                "Organisation":{"OrganisationID":"ABCDE","OrganisationName":"Test Org"},
                "OrgPolicyCaseAssignedRole":"TEST_ROLE"
              },
              "hearingHousekeepOption":"NO",
              "additionalApplicationToBeReviewedList":{
                "value":{"code":"1ab2c3cd-4abcd-5efgh-abc0-1ab23c132ab1","label":"C2, 1 January 2021, 12:00pm"},
                "list_items":[{"code":"1ab2c3cd-4abcd-5efgh-abc0-1ab23c132ab1","label":"C2, 1 January 2021, 12:00pm"}]
              },
              "orderCollectionLA":[
                {
                  "id":"31fe02ef-4290-41f7-a731-8aec72749e49",
                  "value":{"translationRequirements":"NO"}
                }
              ]
            }
            """;

        CaseData caseData = objectMapper.readValue(json, CaseData.class);

        assertThat(caseData.getAllocateJudgeEventData().getJudgeType()).isEqualTo(JudgeType.SALARIED_JUDGE);
        assertThat(caseData.getAllocateJudgeEventData().getJudicialUser().getPersonalCode()).isEqualTo("1234");

        assertThat(caseData.getManageDocumentEventData().getManageDocumentAction())
            .isEqualTo(ManageDocumentAction.UPLOAD_DOCUMENTS);

        assertThat(caseData.getC110A().getSubmittedForm().getFilename()).isEqualTo("app.pdf");
        assertThat(caseData.getC110A().getSubmittedForm().getBinaryUrl()).isEqualTo("testUrl");
        assertThat(caseData.getC110A().getSubmittedFormTranslationRequirements())
            .isEqualTo(LanguageTranslationRequirement.ENGLISH_TO_WELSH);

        assertThat(caseData.getNoticeOfChangeAnswersData().getNoticeOfChangeAnswers0().getRespondentFirstName())
            .isEqualTo("Joe");
        assertThat(caseData.getNoticeOfChangeAnswersData().getNoticeOfChangeAnswers0().getRespondentLastName())
            .isEqualTo("Bloggs");

        assertThat(caseData.getRespondentPolicyData().getRespondentPolicy0().getOrganisation().getOrganisationID())
            .isEqualTo("ABCDE");
        assertThat(caseData.getRespondentPolicyData().getRespondentPolicy0().getOrgPolicyCaseAssignedRole())
            .isEqualTo("TEST_ROLE");

        assertThat(caseData.getManageHearingHousekeepEventData().getHearingHousekeepOption()).isEqualTo(YesNo.NO);

        assertThat(caseData.getConfirmApplicationReviewedEventData().getAdditionalApplicationToBeReviewedList()
            .getListItems())
            .hasSize(1);
        assertThat(caseData.getConfirmApplicationReviewedEventData().getAdditionalApplicationToBeReviewedList()
            .getListItems()
            .get(0).getLabel()).isEqualTo("C2, 1 January 2021, 12:00pm");

        assertThat(caseData.getConfidentialOrders().getOrderCollectionLA()).hasSize(1);
    }

    @Test
    void shouldDeserializeDatesEnumsAndInheritedParentFields() throws Exception {
        String json = """
            {
              "dateOfIssue":"2026-11-26",
              "dateAndTimeOfIssue":"2026-11-26T10:30:00",
              "hearingStartDate":"2026-12-01T09:15:00",
              "skipPaymentPage":"NO",
              "listingDetails":"Urgent listing required",
              "manageDocumentAction":"UPLOAD_DOCUMENTS"
            }
            """;

        CaseData caseData = objectMapper.readValue(json, CaseData.class);

        assertThat(caseData.getDateOfIssue()).isEqualTo(LocalDate.of(2026, 11, 26));
        assertThat(caseData.getDateAndTimeOfIssue()).isEqualTo(LocalDateTime.of(2026, 11, 26, 10, 30));
        assertThat(caseData.getHearingStartDate()).isEqualTo(LocalDateTime.of(2026, 12, 1, 9, 15));

        assertThat(caseData.getSkipPaymentPage()).isEqualTo(YesNo.NO);
        assertThat(caseData.getListingDetails()).isEqualTo("Urgent listing required");
        assertThat(caseData.getManageDocumentEventData().getManageDocumentAction())
            .isEqualTo(ManageDocumentAction.UPLOAD_DOCUMENTS);
    }

    @Test
    void shouldDeserializeLegacyYesNoAliasValue() throws Exception {
        String json = "{\"skipPaymentPage\":\"No\"}";

        CaseData caseData = objectMapper.readValue(json, CaseData.class);

        assertThat(caseData.getSkipPaymentPage()).isEqualTo(YesNo.NO);
    }

    @Test
    void shouldHandleCollectionsForNullAndMissingValues() throws Exception {
        CaseData missing = objectMapper.readValue("{}", CaseData.class);
        assertThat(missing.getPastCourtList()).isEmpty();
        assertThat(missing.getLocalAuthorities()).isEmpty();
        assertThat(missing.getAdditionalApplicationType()).isEmpty();

        String jsonWithNulls = """
            {
              "pastCourtList": null,
              "localAuthorities": null,
              "additionalApplicationType": null
            }
            """;

        CaseData withNulls = objectMapper.readValue(jsonWithNulls, CaseData.class);
        assertThat(withNulls.getPastCourtList()).isEmpty();
        assertThat(withNulls.getLocalAuthorities()).isEmpty();
        assertThat(withNulls.getAdditionalApplicationType()).isEmpty();
    }

    @Test
    void shouldDeserializeWithoutJsonIgnoredDerivedFieldsAndStillComputeFromBackingData() throws Exception {
        String json = """
            {
              "orderCollection": [],
              "orderCollectionLA":[
                {
                  "id":"31fe02ef-4290-41f7-a731-8aec72749e49",
                  "value":{}
                }
              ]
            }
            """;

        CaseData caseData = objectMapper.readValue(json, CaseData.class);

        // @JsonIgnore computed getter works from deserialized backing fields
        assertThat(caseData.getAllOrderCollections()).hasSize(1);
    }
}
