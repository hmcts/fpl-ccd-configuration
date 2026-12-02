package uk.gov.hmcts.reform.fpl.json.serializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import uk.gov.hmcts.reform.ccd.model.Organisation;
import uk.gov.hmcts.reform.ccd.model.OrganisationPolicy;
import uk.gov.hmcts.reform.fpl.enums.JudgeType;
import uk.gov.hmcts.reform.fpl.enums.ManageDocumentAction;
import uk.gov.hmcts.reform.fpl.model.CaseData;
import uk.gov.hmcts.reform.fpl.model.ConfidentialGeneratedOrders;
import uk.gov.hmcts.reform.fpl.model.JudicialUser;
import uk.gov.hmcts.reform.fpl.model.ManageHearingHousekeepEventData;
import uk.gov.hmcts.reform.fpl.model.NoticeOfChangeAnswersData;
import uk.gov.hmcts.reform.fpl.model.RespondentPolicyData;
import uk.gov.hmcts.reform.fpl.model.common.AdditionalApplicationsBundle;
import uk.gov.hmcts.reform.fpl.model.common.C2DocumentBundle;
import uk.gov.hmcts.reform.fpl.model.common.DocumentReference;
import uk.gov.hmcts.reform.fpl.model.event.AllocateJudgeEventData;
import uk.gov.hmcts.reform.fpl.model.event.ConfirmApplicationReviewedEventData;
import uk.gov.hmcts.reform.fpl.model.event.ManageDocumentEventData;
import uk.gov.hmcts.reform.fpl.model.group.C110A;
import uk.gov.hmcts.reform.fpl.model.noticeofchange.NoticeOfChangeAnswers;
import uk.gov.hmcts.reform.fpl.model.order.generated.GeneratedOrder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static uk.gov.hmcts.reform.fpl.enums.LanguageTranslationRequirement.ENGLISH_TO_WELSH;
import static uk.gov.hmcts.reform.fpl.enums.YesNo.NO;
import static uk.gov.hmcts.reform.fpl.utils.ElementUtils.asDynamicList;
import static uk.gov.hmcts.reform.fpl.utils.ElementUtils.element;

public class CaseDataSerializerTest {

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Test
    void shouldSerializeAllJsonUnwrappedFieldsProperly() throws Exception {
        CaseData caseData = CaseData.builder()
            .allocateJudgeEventData(new AllocateJudgeEventData(JudgeType.SALARIED_JUDGE, null,
                JudicialUser.builder().personalCode("1234").build(), null))
            .confidentialOrders(ConfidentialGeneratedOrders.builder().orderCollectionLA(
                List.of(element(GeneratedOrder.builder().build()))).build())
            .manageDocumentEventData(ManageDocumentEventData.builder()
                .manageDocumentAction(ManageDocumentAction.UPLOAD_DOCUMENTS).build())
            .c110A(C110A.builder().submittedForm(DocumentReference.builder().binaryUrl("testUrl")
                    .filename("app.pdf").build()).submittedFormTranslationRequirements(ENGLISH_TO_WELSH).build())
            .noticeOfChangeAnswersData(NoticeOfChangeAnswersData.builder().noticeOfChangeAnswers0(NoticeOfChangeAnswers
                .builder().respondentFirstName("Joe").respondentLastName("Bloggs").build()).build())
            .respondentPolicyData(RespondentPolicyData.builder().respondentPolicy0(OrganisationPolicy.builder()
                    .organisation(Organisation.builder().organisationID("ABCDE").organisationName("Test Org").build())
                    .orgPolicyCaseAssignedRole("TEST_ROLE").build()).build())
            .manageHearingHousekeepEventData(ManageHearingHousekeepEventData.builder().hearingHousekeepOption(NO)
                .build())
            .confirmApplicationReviewedEventData(ConfirmApplicationReviewedEventData.builder()
                .additionalApplicationToBeReviewedList(asDynamicList(List.of(element(AdditionalApplicationsBundle
                    .builder()
                        .uploadedDateTime("1 January 2021, 12:00pm")
                        .author("TESTING1")
                        .c2DocumentBundle(C2DocumentBundle.builder()
                            .uploadedDateTime("1 January 2021, 12:00pm").build())
                        .applicationReviewed(NO)
                        .build())), UUID.randomUUID(), AdditionalApplicationsBundle::toLabel)).build()).build();

        String json = objectMapper.writeValueAsString(caseData);

        // flattened/unwrapped field content is present
        assertThat(json).contains("\"judgeType\":\"SALARIED_JUDGE\"");
        assertThat(json).contains("\"personalCode\":\"1234\"");

        assertThat(json).contains("\"manageDocumentAction\":\"UPLOAD_DOCUMENTS\"");

        assertThat(json).contains("\"submittedForm\":{\"document_filename\":\"app.pdf\""
            + ",\"document_binary_url\":\"testUrl\"}");
        assertThat(json).contains("\"submittedFormTranslationRequirements\":\"ENGLISH_TO_WELSH\"");
        assertThat(json).contains("\"submittedFormNeedTranslation\":\"YES\"");

        assertThat(json).contains("\"noticeOfChangeAnswers0\":{\"respondentFirstName\":\"Joe\""
            + ",\"respondentLastName\":\"Bloggs\"}");

        assertThat(json).contains("\"respondentPolicy0\":{\"Organisation\":{\"OrganisationID\":\"ABCDE\""
            + ",\"OrganisationName\":\"Test Org\"},\"OrgPolicyCaseAssignedRole\":\"TEST_ROLE\"}");

        assertThat(json).contains("\"hearingHousekeepOption\":\"NO\"");

        assertThat(json).contains("\"additionalApplicationToBeReviewedList\":{");
        assertThat(json).contains("\"label\":\"C2, 1 January 2021, 12:00pm\"");

        // confidential orders flattened fields
        assertThat(json).contains("\"orderCollectionLA\":[{");
        assertThat(json).contains("\"translationRequirements\":\"NO\"");
        assertThat(json).contains("\"needTranslation\":\"NO\"");

        // guard: no nested wrapper objects for @JsonUnwrapped fields
        assertThat(json).doesNotContain("\"allocateJudgeEventData\":{");
        assertThat(json).doesNotContain("\"confidentialOrders\":{");
        assertThat(json).doesNotContain("\"manageDocumentEventData\":{");
        assertThat(json).doesNotContain("\"c110A\":{");
        assertThat(json).doesNotContain("\"noticeOfChangeAnswersData\":{");
        assertThat(json).doesNotContain("\"respondentPolicyData\":{");
        assertThat(json).doesNotContain("\"manageHearingHousekeepEventData\":{");
        assertThat(json).doesNotContain("\"confirmApplicationReviewedEventData\":{");
    }

    @Test
    void shouldRoundTripDatesEnumsAndInheritedParentFields() throws Exception {
        LocalDate dateOfIssue = LocalDate.of(2026, 11, 26);
        LocalDateTime issueDateTime = LocalDateTime.of(2026, 11, 26, 10, 30);
        LocalDateTime hearingStart = LocalDateTime.of(2026, 12, 1, 9, 15);

        CaseData caseData = CaseData.builder()
            .dateOfIssue(dateOfIssue)
            .dateAndTimeOfIssue(issueDateTime)
            .hearingStartDate(hearingStart)
            .skipPaymentPage(NO) // inherited from CaseDataParent
            .listingDetails("Urgent listing required") // inherited from CaseDataParent
            .manageDocumentEventData(ManageDocumentEventData.builder()
                .manageDocumentAction(ManageDocumentAction.UPLOAD_DOCUMENTS)
                .build())
            .build();

        String json = objectMapper.writeValueAsString(caseData);

        // enums + inherited fields are serialized
        assertThat(json).contains("\"manageDocumentAction\":\"UPLOAD_DOCUMENTS\"");
        assertThat(json).contains("\"skipPaymentPage\":\"NO\"");
        assertThat(json).contains("\"listingDetails\":\"Urgent listing required\"");

        // round-trip guards date/time mapping stability
        CaseData roundTrip = objectMapper.readValue(json, CaseData.class);
        assertThat(roundTrip.getDateOfIssue()).isEqualTo(dateOfIssue);
        assertThat(roundTrip.getDateAndTimeOfIssue()).isEqualTo(issueDateTime);
        assertThat(roundTrip.getHearingStartDate()).isEqualTo(hearingStart);
        assertThat(roundTrip.getSkipPaymentPage()).isEqualTo(NO);
        assertThat(roundTrip.getListingDetails()).isEqualTo("Urgent listing required");
        assertThat(roundTrip.getManageDocumentEventData().getManageDocumentAction())
            .isEqualTo(ManageDocumentAction.UPLOAD_DOCUMENTS);
    }

    @Test
    void shouldDeserializeLegacyYesNoAliasValue() throws Exception {
        String json = "{\"skipPaymentPage\":\"No\"}";

        CaseData caseData = objectMapper.readValue(json, CaseData.class);

        assertThat(caseData.getSkipPaymentPage()).isEqualTo(NO);
    }

    @Test
    void shouldHandleCollectionsForNullAndMissingValues() throws Exception {
        CaseData empty = objectMapper.readValue("{}", CaseData.class);

        // missing -> defaults through getters
        assertThat(empty.getPastCourtList()).isEmpty();
        assertThat(empty.getLocalAuthorities()).isEmpty();
        assertThat(empty.getAdditionalApplicationType()).isEmpty();

        String json = objectMapper.writeValueAsString(empty);

        // serialized shape: empty collections and nulls remain stable
        assertThat(json).contains("\"pastCourtList\":[]");
        assertThat(json).contains("\"localAuthorities\":[]");
        assertThat(json).contains("\"additionalApplicationType\":[]");
        assertThat(json).contains("\"applicants\":null");
    }

    @Test
    void shouldNotSerializeJsonIgnoredDerivedGetters() throws Exception {
        CaseData caseData = CaseData.builder()
            .dateSubmitted(LocalDate.of(2026, 1, 1))
            .build();

        String json = objectMapper.writeValueAsString(caseData);

        // @JsonIgnore derived/helper getters should not leak into JSON
        assertThat(json).doesNotContain("\"allApplicants\":");
        assertThat(json).doesNotContain("\"allRespondents\":");
        assertThat(json).doesNotContain("\"allChildren\":");
        assertThat(json).doesNotContain("\"allOrderCollections\":");
        assertThat(json).doesNotContain("\"complianceDeadline\":");
    }
}
