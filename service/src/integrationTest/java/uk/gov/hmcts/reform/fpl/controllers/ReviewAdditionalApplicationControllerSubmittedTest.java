package uk.gov.hmcts.reform.fpl.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.OverrideAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import uk.gov.hmcts.reform.fpl.events.cmo.C2ApplicationListedAtNextHearingEvent;
import uk.gov.hmcts.reform.fpl.events.cmo.DraftOrdersApproved;
import uk.gov.hmcts.reform.fpl.handlers.cmo.C2ApplicationListedAtNextHearingEventHandler;
import uk.gov.hmcts.reform.fpl.handlers.cmo.DraftOrdersApprovedEventHandler;
import uk.gov.hmcts.reform.fpl.model.CaseData;
import uk.gov.hmcts.reform.fpl.model.event.ConfirmApplicationReviewedEventData;
import uk.gov.hmcts.reform.fpl.model.markdown.MarkdownData;
import uk.gov.hmcts.reform.fpl.service.additionalapplications.ApplicationRefusalOrderService;
import uk.gov.hmcts.reform.fpl.service.additionalapplications.ReviewAdditionalApplicationService;
import uk.gov.hmcts.reform.fpl.service.ccd.CoreCaseDataService;
import uk.gov.hmcts.reform.fpl.service.cmo.ApplicationListNextHearingOrderService;
import uk.gov.hmcts.reform.fpl.service.cmo.ApproveDraftOrdersService;
import uk.gov.hmcts.reform.fpl.service.cmo.HearingOrderGenerator;
import uk.gov.hmcts.reform.fpl.service.markdown.ReviewAdditionalApplicationMarkdownService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static uk.gov.hmcts.reform.fpl.enums.ApproveAdditionalAppOptions.APPROVE_APPLICATION_AND_ORDER;
import static uk.gov.hmcts.reform.fpl.enums.YesNo.NO;
import static uk.gov.hmcts.reform.fpl.enums.ApproveAdditionalAppOptions.LIST;

@WebMvcTest(ReviewAdditionalApplicationController.class)
@OverrideAutoConfiguration(enabled = true)
@RecordApplicationEvents
class ReviewAdditionalApplicationControllerSubmittedTest extends AbstractCallbackTest {

    private static final long CASE_ID = 12345L;

    @Autowired
    private ApplicationEvents applicationEvents;

    @MockBean
    private CoreCaseDataService coreCaseDataService;

    @MockBean
    private ApproveDraftOrdersService approveDraftOrdersService;

    @MockBean
    private ReviewAdditionalApplicationService reviewAdditionalApplicationService;

    @MockBean
    private ReviewAdditionalApplicationMarkdownService markdownService;

    @MockBean
    private HearingOrderGenerator hearingOrderGenerator;

    @MockBean
    private ApplicationRefusalOrderService refusalOrderService;

    @MockBean
    private ApplicationListNextHearingOrderService listNextHearingOrderService;

    @MockBean
    private DraftOrdersApprovedEventHandler draftOrdersApprovedEventHandler;

    @MockBean
    private C2ApplicationListedAtNextHearingEventHandler c2ApplicationListedAtNextHearingEventHandler;

    ReviewAdditionalApplicationControllerSubmittedTest() {
        super("review-additional-application");
    }

    @Test
    void shouldPublishNotificationEventOnceAfterSuccessfulInternalUpdate() {
        final CaseData submittedCaseData = buildSubmittedCaseData();
        final CaseData updatedCaseData = CaseData.builder()
            .id(CASE_ID)
            .caseName("Updated case")
            .build();

        when(coreCaseDataService.performPostSubmitCallbackWithoutChange(
            CASE_ID, "internal-change-approve-add-apps"))
            .thenReturn(asCaseDetails(submittedCaseData));


        when(coreCaseDataService.findCaseDetailsByIdAsSystemUser(String.valueOf(CASE_ID)))
            .thenReturn(asCaseDetails(updatedCaseData));

        DraftOrdersApproved event =
            new DraftOrdersApproved(updatedCaseData, List.of(), List.of());

        when(reviewAdditionalApplicationService.buildEventsToPublish(any(), any()))
            .thenReturn(List.of(event));

        stubConfirmationMessage();

        postSubmittedEvent(submittedCaseData);

        verify(coreCaseDataService)
            .findCaseDetailsByIdAsSystemUser(String.valueOf(CASE_ID));
        verify(reviewAdditionalApplicationService)
            .buildEventsToPublish(updatedCaseData, submittedCaseData);
        assertThat(applicationEvents.stream(DraftOrdersApproved.class).toList())
            .containsExactly(event);
    }

    @Test
    void shouldNotBuildOrPublishNotificationEventsWhenInternalUpdateFails() {
        when(coreCaseDataService.performPostSubmitCallbackWithoutChange(
            CASE_ID, "internal-change-approve-add-apps"))
            .thenReturn(null);

        stubConfirmationMessage();

        postSubmittedEvent(buildSubmittedCaseData());

        verify(coreCaseDataService, never())
            .findCaseDetailsByIdAsSystemUser(any());

        assertThat(applicationEvents.stream(C2ApplicationListedAtNextHearingEvent.class)
            .count()).isZero();
    }

    @Test
    void shouldPublishNextHearingEventOnceAfterSuccessfulInternalUpdate() {
        final CaseData submittedCaseData = buildSubmittedCaseData().toBuilder()
            .approveAdditionalAppRouter(LIST)
            .build();

        final CaseData updatedCaseData = CaseData.builder()
            .id(CASE_ID)
            .caseName("Updated case")
            .build();

        when(coreCaseDataService.performPostSubmitCallbackWithoutChange(
            CASE_ID, "internal-change-approve-add-apps"))
            .thenReturn(asCaseDetails(submittedCaseData));

        when(coreCaseDataService.findCaseDetailsByIdAsSystemUser(String.valueOf(CASE_ID)))
            .thenReturn(asCaseDetails(updatedCaseData));

        final C2ApplicationListedAtNextHearingEvent event =
            C2ApplicationListedAtNextHearingEvent.builder()
                .caseData(updatedCaseData)
                .orderTitle("Next hearing test order")
                .build();

        when(reviewAdditionalApplicationService.buildEventsToPublish(any(), any()))
            .thenReturn(List.of(event));

        stubConfirmationMessage();

        postSubmittedEvent(submittedCaseData);

        verify(coreCaseDataService)
            .findCaseDetailsByIdAsSystemUser(String.valueOf(CASE_ID));
        verify(reviewAdditionalApplicationService)
            .buildEventsToPublish(updatedCaseData, submittedCaseData);

        assertThat(applicationEvents.stream(C2ApplicationListedAtNextHearingEvent.class)
            .toList()).containsExactly(event);
    }

    private CaseData buildSubmittedCaseData() {
        return CaseData.builder()
            .id(CASE_ID)
            .caseName("Test case")
            .approveAdditionalAppRouter(APPROVE_APPLICATION_AND_ORDER)
            .confirmApplicationReviewedEventData(
                ConfirmApplicationReviewedEventData.builder()
                    .reviewAdditionalAppIsConfidential(NO)
                    .build())
            .build();
    }

    private void stubConfirmationMessage() {
        MarkdownData markdownData = mock(MarkdownData.class);
        when(markdownData.getHeader()).thenReturn("Application reviewed");
        when(markdownData.getBody()).thenReturn("Review completed");

        when(markdownService.getMarkdownData(
            any(), any(boolean.class), any()))
            .thenReturn(markdownData);
    }
}
