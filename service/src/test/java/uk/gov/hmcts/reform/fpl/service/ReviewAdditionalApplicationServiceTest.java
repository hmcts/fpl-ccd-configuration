package uk.gov.hmcts.reform.fpl.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.hmcts.reform.fpl.enums.OtherApplicationType;
import uk.gov.hmcts.reform.fpl.model.CaseData;
import uk.gov.hmcts.reform.fpl.model.ConfidentialRefusedOrders;
import uk.gov.hmcts.reform.fpl.model.HearingBooking;
import uk.gov.hmcts.reform.fpl.model.common.AdditionalApplicationsBundle;
import uk.gov.hmcts.reform.fpl.model.common.C2DocumentBundle;
import uk.gov.hmcts.reform.fpl.model.common.DocumentReference;
import uk.gov.hmcts.reform.fpl.model.common.Element;
import uk.gov.hmcts.reform.fpl.model.common.OtherApplicationsBundle;
import uk.gov.hmcts.reform.fpl.model.event.C2AdditionalApplicationEventData;
import uk.gov.hmcts.reform.fpl.model.event.ConfirmApplicationReviewedEventData;
import uk.gov.hmcts.reform.fpl.model.order.DraftOrder;
import uk.gov.hmcts.reform.fpl.model.order.HearingOrder;
import uk.gov.hmcts.reform.fpl.model.order.HearingOrdersBundle;
import uk.gov.hmcts.reform.fpl.model.order.generated.GeneratedOrder;
import uk.gov.hmcts.reform.fpl.service.additionalapplications.ApplicationRefusalOrderService;
import uk.gov.hmcts.reform.fpl.service.additionalapplications.ReviewAdditionalApplicationService;
import uk.gov.hmcts.reform.fpl.service.cmo.ApplicationListNextHearingOrderService;
import uk.gov.hmcts.reform.fpl.service.cmo.ApproveDraftOrdersService;
import uk.gov.hmcts.reform.fpl.service.cmo.HearingOrderGenerator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Spy;
import uk.gov.hmcts.reform.fpl.enums.ApproveAdditionalAppOptions;
import uk.gov.hmcts.reform.fpl.events.cmo.C2ApplicationRejectedEvent;
import uk.gov.hmcts.reform.fpl.events.cmo.DraftOrdersApproved;
import uk.gov.hmcts.reform.fpl.events.cmo.DraftOrdersRejected;
import uk.gov.hmcts.reform.fpl.events.cmo.ReviewCMOEvent;
import uk.gov.hmcts.reform.fpl.service.cmo.DraftOrdersEventNotificationBuilder;
import uk.gov.hmcts.reform.fpl.events.cmo.C2ApplicationListedAtNextHearingEvent;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static uk.gov.hmcts.reform.fpl.enums.CMOStatus.REFUSED;
import static uk.gov.hmcts.reform.fpl.enums.CMOStatus.RETURNED;
import static uk.gov.hmcts.reform.fpl.enums.YesNo.NO;
import static uk.gov.hmcts.reform.fpl.enums.YesNo.YES;
import static uk.gov.hmcts.reform.fpl.utils.ElementUtils.asDynamicList;
import static uk.gov.hmcts.reform.fpl.utils.ElementUtils.element;
import static uk.gov.hmcts.reform.fpl.utils.TestDataHelper.testDocumentReference;

import static uk.gov.hmcts.reform.fpl.enums.CMOStatus.APPROVED;
import static uk.gov.hmcts.reform.fpl.enums.HearingOrderType.C21;

@ExtendWith(MockitoExtension.class)
class ReviewAdditionalApplicationServiceTest {

    @Mock
    private ApproveDraftOrdersService approveDraftOrdersService;

    @Mock
    private HearingOrderGenerator hearingOrderGenerator;

    @Mock
    private ApplicationListNextHearingOrderService applicationListNextHearingOrderService;

    @Mock
    private ApplicationRefusalOrderService applicationRefusalOrderService;

    @Spy
    private DraftOrdersEventNotificationBuilder draftOrdersEventNotificationBuilder =
        new DraftOrdersEventNotificationBuilder();

    @InjectMocks
    private ReviewAdditionalApplicationService reviewAdditionalApplicationService;

    private static final String JUDGE_NAME_TITLE = "District Judge Example";
    private static final String REFUSED_REASON = "Reason refused";

    private static final Element<AdditionalApplicationsBundle> REVIEWED_BUNDLE =
        element(AdditionalApplicationsBundle.builder()
           .uploadedDateTime("1 January 2021, 12:00pm")
           .author("TEST_REVIEWED")
           .c2DocumentBundle(C2DocumentBundle.builder().uploadedDateTime("1 January 2021, 12:00pm").build())
           .applicationReviewed(YES)
           .build());

    private static final Element<AdditionalApplicationsBundle> NEW_BUNDLE_1 =
        element(AdditionalApplicationsBundle.builder()
            .uploadedDateTime("1 January 2021, 12:00pm")
            .author("TESTING1")
            .c2DocumentBundle(C2DocumentBundle.builder()
                .uploadedDateTime("1 January 2021, 12:00pm").build())
            .applicationReviewed(NO)
            .build());

    private static final Element<AdditionalApplicationsBundle> NEW_BUNDLE_2 =
        element(AdditionalApplicationsBundle.builder()
            .uploadedDateTime("1 January 2021, 12:00pm")
            .author("TESTING2")
            .otherApplicationsBundle(OtherApplicationsBundle.builder()
                .applicationType(OtherApplicationType.C1_TERMINATION_OF_APPOINTMENT_OF_A_GUARDIAN)
                .uploadedDateTime("1 January 2021, 12:00pm").build())
            .applicationReviewed(NO)
            .build());

    @Test
    void shouldInitEventFieldWithListOfBundlesToBeReviewed() {

        CaseData caseData = CaseData.builder()
            .additionalApplicationsBundle(List.of(REVIEWED_BUNDLE, NEW_BUNDLE_1, NEW_BUNDLE_2))
            .build();

        Map<String, Object> resultMap = reviewAdditionalApplicationService.initEventField(caseData);

        Map<String, Object> expectedMap = Map.of(
            "hasApplicationToBeReviewed", YES,
            "onlyOneApplicationToBeReviewed", NO,
            "additionalApplicationToBeReviewedList",
            asDynamicList(List.of(NEW_BUNDLE_1, NEW_BUNDLE_2), AdditionalApplicationsBundle::toLabel),
            "reviewOrderUrgency", NO,
            "addCoverSheet", NO
        );

        assertThat(resultMap).isEqualTo(expectedMap);
    }

    @Test
    void shouldInitEventFieldWithOutBundlesToBeReviewed() {

        CaseData caseData = CaseData.builder()
            .additionalApplicationsBundle(List.of(REVIEWED_BUNDLE))
            .build();

        Map<String, Object> resultMap = reviewAdditionalApplicationService.initEventField(caseData);

        Map<String, Object> expectedMap = Map.of(
            "hasApplicationToBeReviewed", NO,
            "onlyOneApplicationToBeReviewed", NO,
            "reviewOrderUrgency", NO,
            "addCoverSheet", NO
            );

        assertThat(resultMap).isEqualTo(expectedMap);
    }

    @Test
    void shouldInitEventFieldWithOneBundleToBeReviewed() {

        CaseData caseData = CaseData.builder()
            .additionalApplicationsBundle(List.of(REVIEWED_BUNDLE, NEW_BUNDLE_1))
            .build();

        Map<String, Object> resultMap = reviewAdditionalApplicationService.initEventField(caseData);

        assertThat(resultMap)
            .containsEntry("hasApplicationToBeReviewed", YES)
            .containsEntry("onlyOneApplicationToBeReviewed", YES)
            .containsEntry("hasC2ToBeReview", YES)
            .containsEntry("hasOtherToBeReview", NO)
            .containsEntry("uploadedDraftOrder", null)
            .containsEntry("reviewOrderUrgency", NO)
            .containsEntry("addCoverSheet", NO)
            .containsEntry("c2AdditionalApplicationToBeReview",
                buildReviewC2AdditionalApplicationEventData(NEW_BUNDLE_1.getValue()));
    }

    @Test
    void shouldGetSelectedApplicationsToBeReviewed() {
        CaseData caseData = CaseData.builder()
            .additionalApplicationsBundle(List.of(REVIEWED_BUNDLE, NEW_BUNDLE_1, NEW_BUNDLE_2))
            .confirmApplicationReviewedEventData(ConfirmApplicationReviewedEventData.builder()
                .additionalApplicationToBeReviewedList(asDynamicList(List.of(NEW_BUNDLE_1, NEW_BUNDLE_2),
                    NEW_BUNDLE_1.getId(), AdditionalApplicationsBundle::toLabel))
                .build())
            .build();

        Element<AdditionalApplicationsBundle> result =
            reviewAdditionalApplicationService.getSelectedApplicationsToBeReviewed(caseData);

        assertThat(result).isEqualTo(NEW_BUNDLE_1);
    }

    @Test
    void shouldThrowExceptionWhenSelectedBundleNotFound() {
        CaseData caseData = CaseData.builder()
            .additionalApplicationsBundle(List.of(REVIEWED_BUNDLE, NEW_BUNDLE_1, NEW_BUNDLE_2))
            .confirmApplicationReviewedEventData(ConfirmApplicationReviewedEventData.builder()
                .additionalApplicationToBeReviewedList(asDynamicList(List.of(NEW_BUNDLE_1, NEW_BUNDLE_2),
                    UUID.randomUUID(), AdditionalApplicationsBundle::toLabel))
                .build())
            .build();

        assertThatThrownBy(() -> reviewAdditionalApplicationService.getSelectedApplicationsToBeReviewed(caseData))
            .isInstanceOf(NoSuchElementException.class)
            .hasMessage("No value present");
    }

    @Test
    void shouldMarkSelectedApplicationsAsReviewed() {
        CaseData caseData = CaseData.builder()
            .additionalApplicationsBundle(List.of(REVIEWED_BUNDLE, NEW_BUNDLE_1, NEW_BUNDLE_2))
            .confirmApplicationReviewedEventData(ConfirmApplicationReviewedEventData.builder()
                .additionalApplicationToBeReviewedList(asDynamicList(List.of(NEW_BUNDLE_1, NEW_BUNDLE_2),
                    NEW_BUNDLE_1.getId(), AdditionalApplicationsBundle::toLabel))
                .build())
            .build();

        List<Element<AdditionalApplicationsBundle>> resultList =
            reviewAdditionalApplicationService.markSelectedBundleAsReviewed(caseData);

        List<Element<AdditionalApplicationsBundle>> expectedList =
            List.of(REVIEWED_BUNDLE,
                element(NEW_BUNDLE_1.getId(), NEW_BUNDLE_1.getValue().toBuilder().applicationReviewed(YES).build()),
                NEW_BUNDLE_2);

        assertThat(resultList).isEqualTo(expectedList);
    }

    @Test
    void shouldThrowWhenMarkingUnknownApplicationAsReviewed() {
        CaseData caseData = CaseData.builder()
            .additionalApplicationsBundle(List.of(REVIEWED_BUNDLE, NEW_BUNDLE_1, NEW_BUNDLE_2))
            .confirmApplicationReviewedEventData(ConfirmApplicationReviewedEventData.builder()
                .additionalApplicationToBeReviewedList(asDynamicList(List.of(NEW_BUNDLE_1, NEW_BUNDLE_2),
                    UUID.randomUUID(), AdditionalApplicationsBundle::toLabel))
                .build())
            .build();

        assertThatThrownBy(() -> reviewAdditionalApplicationService.markSelectedBundleAsReviewed(caseData))
            .isInstanceOf(NoSuchElementException.class)
            .hasMessage("No value present");
    }

    @Test
    void shouldReturnDraftOrderToApplicantAndUpdateRefusedOrders() {
        UUID draftOrderId = UUID.randomUUID();
        Element<HearingOrder> draftOrder = element(draftOrderId, HearingOrder.builder()
            .order(DocumentReference.builder().filename("draft-order.docx").build())
            .build());
        Element<HearingOrder> rejectedOrder = element(draftOrderId,
            draftOrder.getValue().toBuilder().status(RETURNED).requestedChanges("Applicant needs to make changes")
                .build());
        Element<HearingOrdersBundle> hearingBundle = element(HearingOrdersBundle.builder()
            .orders(new ArrayList<>(List.of(draftOrder)))
            .ordersCTSC(new ArrayList<>())
            .build());

        CaseData caseData = CaseData.builder()
            .hearingOrdersBundlesDrafts(new ArrayList<>(List.of(hearingBundle)))
            .build();

        when(hearingOrderGenerator.buildRejectedHearingOrder(draftOrder,
            "Applicant needs to make changes to the order", RETURNED)).thenReturn(rejectedOrder);
        when(approveDraftOrdersService.updateHearingDraftOrdersBundle(caseData, hearingBundle))
            .thenReturn(Map.of("hearingOrdersBundlesDrafts", List.of()));

        Map<String, Object> result = reviewAdditionalApplicationService.returnDraftOrderToApplicant(caseData,
            hearingBundle, draftOrderId, null);

        assertThat(result.get("refusedHearingOrders")).isEqualTo(List.of(rejectedOrder));
        assertThat(result.get("hearingOrdersBundlesDrafts")).isEqualTo(List.of());
        assertThat(result.get("ordersToBeSent")).isEqualTo(List.of(rejectedOrder));
        verify(approveDraftOrdersService).updateHearingDraftOrdersBundle(caseData, hearingBundle);
    }

    @Test
    void shouldReturnConfidentialDraftOrderAndUpdateMatchingRefusedSuffix() {
        UUID draftOrderId = UUID.randomUUID();
        Element<HearingOrder> draftOrder = element(draftOrderId, HearingOrder.builder()
            .orderConfidential(DocumentReference.builder().filename("draft-order.docx").build())
            .build());
        Element<HearingOrder> rejectedOrder = element(draftOrderId,
            draftOrder.getValue().toBuilder().status(RETURNED).requestedChanges("Applicant needs to make changes")
                .build());
        Element<HearingOrdersBundle> hearingBundle = element(HearingOrdersBundle.builder()
            .orders(new ArrayList<>())
            .ordersCTSC(new ArrayList<>())
            .ordersLA(new ArrayList<>(List.of(draftOrder)))
            .build());

        CaseData caseData = CaseData.builder()
            .hearingOrdersBundlesDrafts(new ArrayList<>(List.of(hearingBundle)))
            .confidentialRefusedOrders(ConfidentialRefusedOrders.builder().build())
            .build();

        when(hearingOrderGenerator.buildRejectedHearingOrder(draftOrder,
            "Applicant needs to make changes to the order", RETURNED)).thenReturn(rejectedOrder);
        when(approveDraftOrdersService.updateHearingDraftOrdersBundle(caseData, hearingBundle))
            .thenReturn(Map.of("hearingOrdersBundlesDrafts", List.of()));

        Map<String, Object> result = reviewAdditionalApplicationService.returnDraftOrderToApplicant(caseData,
            hearingBundle, draftOrderId, null);

        assertThat(result.get("refusedHearingOrdersLA")).isEqualTo(List.of(rejectedOrder));
        assertThat(result).doesNotContainKey("refusedHearingOrders");
        assertThat(result.get("hearingOrdersBundlesDrafts")).isEqualTo(List.of());
        assertThat(result.get("ordersToBeSent")).isEqualTo(List.of(rejectedOrder));
        verify(approveDraftOrdersService).updateHearingDraftOrdersBundle(caseData, hearingBundle);
    }

    @Test
    void shouldUseProvidedRequestedChanges() {
        UUID draftOrderId = UUID.randomUUID();
        String requestedChanges = "Please amend paragraph 3 and correct child DOB";

        Element<HearingOrder> draftOrder = element(draftOrderId, HearingOrder.builder()
            .order(DocumentReference.builder().filename("draft-order.docx").build())
            .build());
        Element<HearingOrder> rejectedOrder = element(draftOrderId,
            draftOrder.getValue().toBuilder().status(RETURNED).requestedChanges(requestedChanges).build());
        Element<HearingOrdersBundle> hearingBundle = element(HearingOrdersBundle.builder()
            .orders(new ArrayList<>(List.of(draftOrder)))
            .ordersCTSC(new ArrayList<>())
            .build());

        CaseData caseData = CaseData.builder()
            .hearingOrdersBundlesDrafts(new ArrayList<>(List.of(hearingBundle)))
            .build();

        when(hearingOrderGenerator.buildRejectedHearingOrder(draftOrder, requestedChanges, RETURNED))
            .thenReturn(rejectedOrder);
        when(approveDraftOrdersService.updateHearingDraftOrdersBundle(caseData, hearingBundle))
            .thenReturn(Map.of("hearingOrdersBundlesDrafts", List.of()));

        Map<String, Object> result = reviewAdditionalApplicationService.returnDraftOrderToApplicant(
            caseData,
            hearingBundle,
            draftOrderId,
            requestedChanges
        );

        assertThat(result.get("refusedHearingOrders")).isEqualTo(List.of(rejectedOrder));
        verify(hearingOrderGenerator).buildRejectedHearingOrder(eq(draftOrder), eq(requestedChanges), eq(RETURNED));
        verify(approveDraftOrdersService).updateHearingDraftOrdersBundle(caseData, hearingBundle);
    }

    @Test
    void shouldCreateListAtNextHearingOrderAndKeepDraftForNonConfidentialApplication() {
        UUID draftOrderId = UUID.randomUUID();
        Element<HearingOrder> draftOrder = element(draftOrderId, HearingOrder.builder()
            .order(DocumentReference.builder().filename("draft-order.docx").build())
            .build());
        Element<HearingOrdersBundle> hearingBundle = element(HearingOrdersBundle.builder()
            .orders(new ArrayList<>(List.of(draftOrder)))
            .ordersCTSC(new ArrayList<>())
            .build());

        LocalDateTime nextHearingDate = LocalDateTime.now().plusDays(3);
        CaseData caseData = CaseData.builder()
            .additionalApplicationsBundle(List.of(element(AdditionalApplicationsBundle.builder()
                .uploadedDateTime("1 January 2021, 12:00pm")
                .applicationReviewed(NO)
                .c2DocumentBundle(C2DocumentBundle.builder()
                    .draftOrdersBundle(List.of(element(draftOrderId, DraftOrder.builder().build())))
                    .build())
                .build())))
            .hearingOrdersBundlesDrafts(List.of(hearingBundle))
            .hearingDetails(List.of(element(HearingBooking.builder()
                .startDate(nextHearingDate)
                .build())))
            .build();

        ConfirmApplicationReviewedEventData eventData = ConfirmApplicationReviewedEventData.builder()
            .judgeNameAndTitle("District Judge Example")
            .reviewAdditionalAppIsConfidential(NO)
            .c2AdditionalApplicationToBeReview(C2AdditionalApplicationEventData.builder()
                .uploadedDateTime("1 January 2021, 12:00pm")
                .build())
            .build();

        Element<GeneratedOrder> listAtNextHearingOrder = element(GeneratedOrder.builder()
            .title("List at next hearing order")
            .build());
        when(applicationListNextHearingOrderService.buildListAtNextHearingOrder(any(), any(), any(), any(), eq(false)))
            .thenReturn(listAtNextHearingOrder);

        Map<String, Object> result = reviewAdditionalApplicationService.listApplicationAtNextHearing(
            caseData,
            hearingBundle,
            draftOrderId,
            eventData
        );

        assertThat(result.get("orderCollection")).isEqualTo(List.of(listAtNextHearingOrder));
        assertThat(hearingBundle.getValue().getOrders()).extracting(Element::getId).containsExactly(draftOrderId);
    }

    @Test
    void shouldCreateListAtNextHearingOrderInMatchingConfidentialCollection() {
        UUID draftOrderId = UUID.randomUUID();
        Element<HearingOrder> draftOrder = element(draftOrderId, HearingOrder.builder()
            .orderConfidential(DocumentReference.builder().filename("draft-order.docx").build())
            .build());
        Element<HearingOrdersBundle> hearingBundle = element(HearingOrdersBundle.builder()
            .orders(new ArrayList<>())
            .ordersCTSC(new ArrayList<>())
            .ordersLA(new ArrayList<>(List.of(draftOrder)))
            .build());

        LocalDateTime nextHearingDate = LocalDateTime.now().plusDays(2);
        CaseData caseData = CaseData.builder()
            .additionalApplicationsBundle(List.of(element(AdditionalApplicationsBundle.builder()
                .uploadedDateTime("1 January 2021, 12:00pm")
                .applicationReviewed(NO)
                .c2DocumentBundle(C2DocumentBundle.builder()
                    .draftOrdersBundle(List.of(element(draftOrderId, DraftOrder.builder().build())))
                    .build())
                .build())))
            .hearingOrdersBundlesDrafts(List.of(hearingBundle))
            .hearingDetails(List.of(element(HearingBooking.builder()
                .startDate(nextHearingDate)
                .build())))
            .build();

        ConfirmApplicationReviewedEventData eventData = ConfirmApplicationReviewedEventData.builder()
            .judgeNameAndTitle("District Judge Example")
            .reviewAdditionalAppIsConfidential(YES)
            .c2AdditionalApplicationToBeReview(C2AdditionalApplicationEventData.builder()
                .uploadedDateTime("1 January 2021, 12:00pm")
                .build())
            .build();

        Element<GeneratedOrder> listAtNextHearingOrder = element(GeneratedOrder.builder()
            .title("List at next hearing order")
            .build());
        when(applicationListNextHearingOrderService.buildListAtNextHearingOrder(any(), any(), any(), any(), eq(true)))
            .thenReturn(listAtNextHearingOrder);

        Map<String, Object> result = reviewAdditionalApplicationService.listApplicationAtNextHearing(
            caseData,
            hearingBundle,
            draftOrderId,
            eventData
        );

        assertThat(result.get("orderCollectionLA")).isEqualTo(List.of(listAtNextHearingOrder));
        assertThat(hearingBundle.getValue().getAllConfidentialOrders()).extracting(Element::getId)
            .containsExactly(draftOrderId);
    }

    @Test
    void shouldThrowWhenListingAtNextHearingAndNoFutureHearingExists() {
        UUID draftOrderId = UUID.randomUUID();
        Element<HearingOrder> draftOrder = element(draftOrderId, HearingOrder.builder()
            .order(DocumentReference.builder().filename("draft-order.docx").build())
            .build());
        Element<HearingOrdersBundle> hearingBundle = element(HearingOrdersBundle.builder()
            .orders(new ArrayList<>(List.of(draftOrder)))
            .ordersCTSC(new ArrayList<>())
            .build());

        CaseData caseData = CaseData.builder()
            .additionalApplicationsBundle(List.of(element(AdditionalApplicationsBundle.builder()
                .uploadedDateTime("1 January 2021, 12:00pm")
                .applicationReviewed(NO)
                .c2DocumentBundle(C2DocumentBundle.builder()
                    .draftOrdersBundle(List.of(element(draftOrderId, DraftOrder.builder().build())))
                    .build())
                .build())))
            .hearingOrdersBundlesDrafts(List.of(hearingBundle))
            .build();

        ConfirmApplicationReviewedEventData eventData = ConfirmApplicationReviewedEventData.builder()
            .judgeNameAndTitle("District Judge Example")
            .reviewAdditionalAppIsConfidential(NO)
            .c2AdditionalApplicationToBeReview(C2AdditionalApplicationEventData.builder()
                .uploadedDateTime("1 January 2021, 12:00pm")
                .build())
            .build();

        assertThatThrownBy(() -> reviewAdditionalApplicationService.listApplicationAtNextHearing(
            caseData,
            hearingBundle,
            draftOrderId,
            eventData
        ))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("Cannot list application at next hearing because no future hearing exists");
    }

    @Test
    void shouldReportFutureHearingExists() {
        CaseData caseData = CaseData.builder()
            .hearingDetails(List.of(element(HearingBooking.builder()
                .startDate(LocalDateTime.now().plusDays(1))
                .build())))
            .build();

        assertThat(reviewAdditionalApplicationService.hasFutureHearing(caseData)).isTrue();
    }

    @Test
    void shouldReportFutureHearingMissing() {
        CaseData caseData = CaseData.builder()
            .hearingDetails(List.of(element(HearingBooking.builder()
                .startDate(LocalDateTime.now().minusDays(1))
                .build())))
            .build();

        assertThat(reviewAdditionalApplicationService.hasFutureHearing(caseData)).isFalse();
    }

    @Test
    void shouldUpdateRefusedHearingOrdersAndRefusalOrders() {
        final UUID hearingOrderId = UUID.randomUUID();
        final UUID refusedOrderId = UUID.randomUUID();
        final UUID refusedHearingOrderId = UUID.randomUUID();

        Element<GeneratedOrder> refusedOrder = element(refusedOrderId, GeneratedOrder.builder()
            .refusalDocument(testDocumentReference()).build());

        Element<HearingOrder> refusedHearingOrder = element(refusedHearingOrderId, HearingOrder.builder()
            .refusedOrder(testDocumentReference()).build());

        Element<HearingOrdersBundle> selectedOrderBundle = element(
            HearingOrdersBundle.builder()
                .hearingId(UUID.randomUUID())
                .orders(new ArrayList<>(List.of(element(hearingOrderId, HearingOrder.builder()
                    .order(testDocumentReference())
                    .build()))))
                .build()
        );

        CaseData caseData = CaseData.builder()
            .additionalApplicationsBundle(List.of(NEW_BUNDLE_1))
            .confirmApplicationReviewedEventData(ConfirmApplicationReviewedEventData.builder()
                .judgeNameAndTitle(JUDGE_NAME_TITLE)
                .reviewAdditionalAppRefusalReason(REFUSED_REASON)
                .c2AdditionalApplicationToBeReview(buildReviewC2AdditionalApplicationEventData(NEW_BUNDLE_1.getValue()))
                .build())
            .build();

        when(applicationRefusalOrderService.buildRefusalOrder(caseData, JUDGE_NAME_TITLE,
            NEW_BUNDLE_1.getValue().getUploadedDateTime(), REFUSED_REASON, false))
            .thenReturn(refusedOrder);

        when(approveDraftOrdersService.rejectDraftOrderWithRequestedChanges(any(), any(), any(), any(), eq(REFUSED),
            any())).thenReturn(refusedHearingOrder);

        Map<String, Object> result = reviewAdditionalApplicationService.addRefusalOrders(
            caseData,
            selectedOrderBundle,
            hearingOrderId
        );

        assertThat(result.get("refusalOrders")).isEqualTo(List.of(refusedOrder));
        assertThat(result.get("refusedHearingOrders")).isEqualTo(List.of(refusedHearingOrder));
        assertThat(selectedOrderBundle.getValue().getOrders()).hasSize(0);
    }

    @ParameterizedTest
    @EnumSource(value = ApproveAdditionalAppOptions.class, names = {
        "APPROVE_APPLICATION_AND_ORDER",
        "APPROVE_APPLICATION_CHANGE_ORDER"
    })
    void shouldBuildApprovalEventForNonConfidentialOrder(ApproveAdditionalAppOptions outcome) {
        final HearingOrder order = HearingOrder.builder()
            .type(C21)
            .status(APPROVED)
            .order(testDocumentReference())
            .build();

        final CaseData updatedCaseData = CaseData.builder()
            .ordersToBeSent(List.of(element(order)))
            .build();

        final CaseData oldCaseData = CaseData.builder()
            .approveAdditionalAppRouter(outcome)
            .build();

        List<ReviewCMOEvent> events =
            reviewAdditionalApplicationService.buildEventsToPublish(updatedCaseData, oldCaseData);

        assertThat(events).hasSize(1);
        assertThat(events.getFirst()).isInstanceOf(DraftOrdersApproved.class);

        DraftOrdersApproved event = (DraftOrdersApproved) events.getFirst();
        assertThat(event.getCaseData()).isEqualTo(updatedCaseData);
        assertThat(event.getApprovedOrders()).containsExactly(order);
        assertThat(event.getApprovedConfidentialOrders()).isEmpty();
    }

    @ParameterizedTest
    @EnumSource(value = ApproveAdditionalAppOptions.class, names = {
        "APPROVE_APPLICATION_AND_ORDER",
        "APPROVE_APPLICATION_CHANGE_ORDER"
    })
    void shouldBuildApprovalEventForConfidentialOrder(ApproveAdditionalAppOptions outcome) {
        final Element<HearingOrder> order = element(HearingOrder.builder()
            .type(C21)
            .status(APPROVED)
            .orderConfidential(testDocumentReference())
            .build());

        final CaseData updatedCaseData = CaseData.builder()
            .ordersToBeSent(List.of(order))
            .build();

        final CaseData oldCaseData = CaseData.builder()
            .approveAdditionalAppRouter(outcome)
            .build();

        List<ReviewCMOEvent> events =
            reviewAdditionalApplicationService.buildEventsToPublish(updatedCaseData, oldCaseData);

        assertThat(events).hasSize(1);
        assertThat(events.getFirst()).isInstanceOf(DraftOrdersApproved.class);

        DraftOrdersApproved event = (DraftOrdersApproved) events.getFirst();
        assertThat(event.getCaseData()).isEqualTo(updatedCaseData);
        assertThat(event.getApprovedOrders()).isEmpty();
        assertThat(event.getApprovedConfidentialOrders()).containsExactly(order);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void shouldBuildRejectedEventWhenApplicantMustChangeOrder(boolean confidential) {
        final DocumentReference document = testDocumentReference();
        final HearingOrder order = HearingOrder.builder()
            .type(C21)
            .status(RETURNED)
            .refusedOrder(document)
            .orderConfidential(confidential ? document : null)
            .requestedChanges("Please correct paragraph 3")
            .build();

        final CaseData updatedCaseData = CaseData.builder()
            .ordersToBeSent(List.of(element(order)))
            .build();

        final CaseData oldCaseData = CaseData.builder()
            .approveAdditionalAppRouter(ApproveAdditionalAppOptions.APPLICANT_CHANGE_ORDER)
            .build();

        List<ReviewCMOEvent> events =
            reviewAdditionalApplicationService.buildEventsToPublish(updatedCaseData, oldCaseData);

        assertThat(events).hasSize(1);
        assertThat(events.getFirst()).isInstanceOf(DraftOrdersRejected.class);

        DraftOrdersRejected event = (DraftOrdersRejected) events.getFirst();
        assertThat(event.getCaseData()).isEqualTo(updatedCaseData);
        assertThat(event.getRejectedOrders()).containsExactly(order);
        assertThat(event.getRejectedOrders().getFirst().getRequestedChanges())
            .isEqualTo("Please correct paragraph 3");
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void shouldBuildRefusalEventForCorrectReviewedApplication(boolean confidential) {
        final UUID draftOrderId = UUID.randomUUID();
        final String applicationDate = "1 January 2026, 12:00pm";
        final String refusalTitle = "Refusal order";

        final C2DocumentBundle c2Bundle = C2DocumentBundle.builder()
            .uploadedDateTime(applicationDate)
            .draftOrdersBundle(List.of(
                element(draftOrderId, DraftOrder.builder().build())))
            .build();

        final AdditionalApplicationsBundle reviewedApplication =
            AdditionalApplicationsBundle.builder()
                .author("applicant@example.com")
                .applicationReviewed(YES)
                .c2DocumentBundle(confidential ? null : c2Bundle)
                .c2DocumentBundleConfidential(confidential ? c2Bundle : null)
                .build();

        final C2AdditionalApplicationEventData reviewedC2 =
            C2AdditionalApplicationEventData.builder()
                .uploadedDateTime(applicationDate)
                .build();

        final CaseData updatedCaseData = CaseData.builder()
            .additionalApplicationsBundle(List.of(
                NEW_BUNDLE_1,
                element(reviewedApplication)))
            .build();

        final CaseData oldCaseData = CaseData.builder()
            .approveAdditionalAppRouter(ApproveAdditionalAppOptions.REFUSE)
            .confirmApplicationReviewedEventData(
                ConfirmApplicationReviewedEventData.builder()
                    .reviewAdditionalAppDraftOrderId(draftOrderId.toString())
                    .c2AdditionalApplicationToBeReview(reviewedC2)
                    .build())
            .build();

        when(applicationRefusalOrderService.getRefusalOrderTitle(applicationDate))
            .thenReturn(refusalTitle);

        List<ReviewCMOEvent> events =
            reviewAdditionalApplicationService.buildEventsToPublish(updatedCaseData, oldCaseData);

        assertThat(events).hasSize(1);
        assertThat(events.getFirst()).isInstanceOf(C2ApplicationRejectedEvent.class);

        C2ApplicationRejectedEvent event = (C2ApplicationRejectedEvent) events.getFirst();
        assertThat(event.getCaseData()).isEqualTo(updatedCaseData);
        assertThat(event.getSelectedAdditionalApplicationBundle())
            .isEqualTo(reviewedApplication);
        assertThat(event.getC2DocumentRefused()).isEqualTo(reviewedC2);
        assertThat(event.getRefusalOrderTitle()).isEqualTo(refusalTitle);
    }

    private static C2AdditionalApplicationEventData buildReviewC2AdditionalApplicationEventData(
            AdditionalApplicationsBundle bundle) {
        boolean isC2Confidential = YES.equals(bundle.getHasConfidentialC2());
        C2DocumentBundle c2ToBeReviewed = (isC2Confidential)
            ? bundle.getC2DocumentBundleConfidential() : bundle.getC2DocumentBundle();
        return C2AdditionalApplicationEventData.builder()
            .routeType(c2ToBeReviewed.getRouteType())
            .applicantName(c2ToBeReviewed.getApplicantName())
            .type(c2ToBeReviewed.getType())
            .confidentialApplication((isC2Confidential)
                ? YES.getValue() + " - only HMCTS will be able to view this application" : NO.getValue())
            .document(c2ToBeReviewed.getDocument())
            .applicationPermissionType(c2ToBeReviewed.getApplicationPermissionType())
            .applicationRelatesToAllChildren(c2ToBeReviewed.getApplicationRelatesToAllChildren())
            .childrenOnApplication(c2ToBeReviewed.getChildrenOnApplication())
            .applicationSummary(c2ToBeReviewed.getApplicationSummary())
            .hasSafeguardingRisk(c2ToBeReviewed.getHasSafeguardingRisk())
            .isHearingAdjournmentRequired(c2ToBeReviewed.getIsHearingAdjournmentRequired())
            .requestedHearingToAdjourn(c2ToBeReviewed.getRequestedHearingToAdjourn())
            .canBeConsideredAtNextHearing(c2ToBeReviewed.getCanBeConsideredAtNextHearing())
            .draftOrdersBundle(c2ToBeReviewed.getDraftOrdersBundle())
            .supplementsBundle(c2ToBeReviewed.getSupplementsBundle())
            .supportingEvidenceBundle(c2ToBeReviewed.getSupportingEvidenceBundle())
            .uploadedDateTime(c2ToBeReviewed.getUploadedDateTime())
            .build();
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void shouldBuildNextHearingEventForCorrectReviewedApplication(boolean confidential) {
        final UUID draftOrderId = UUID.randomUUID();
        final String applicationDate = "1 January 2026, 12:00pm";
        final String orderTitle = "List at next hearing order";

        final C2DocumentBundle c2Bundle = C2DocumentBundle.builder()
            .uploadedDateTime(applicationDate)
            .draftOrdersBundle(List.of(
                element(draftOrderId, DraftOrder.builder().build())))
            .build();

        final AdditionalApplicationsBundle reviewedApplication =
            AdditionalApplicationsBundle.builder()
                .author("applicant@example.com")
                .applicationReviewed(YES)
                .c2DocumentBundle(confidential ? null : c2Bundle)
                .c2DocumentBundleConfidential(confidential ? c2Bundle : null)
                .build();

        final C2AdditionalApplicationEventData reviewedC2 =
            C2AdditionalApplicationEventData.builder()
                .uploadedDateTime(applicationDate)
                .build();

        final CaseData updatedCaseData = CaseData.builder()
            .additionalApplicationsBundle(List.of(
                NEW_BUNDLE_1,
                element(reviewedApplication)))
            .build();

        final CaseData oldCaseData = CaseData.builder()
            .approveAdditionalAppRouter(ApproveAdditionalAppOptions.LIST)
            .confirmApplicationReviewedEventData(
                ConfirmApplicationReviewedEventData.builder()
                    .reviewAdditionalAppDraftOrderId(draftOrderId.toString())
                    .c2AdditionalApplicationToBeReview(reviewedC2)
                    .build())
            .build();

        when(applicationListNextHearingOrderService
            .getListAtNextHearingOrderTitle(applicationDate))
            .thenReturn(orderTitle);

        List<ReviewCMOEvent> events =
            reviewAdditionalApplicationService.buildEventsToPublish(
                updatedCaseData, oldCaseData);

        assertThat(events).hasSize(1);
        assertThat(events.getFirst())
            .isInstanceOf(C2ApplicationListedAtNextHearingEvent.class);

        C2ApplicationListedAtNextHearingEvent event =
            (C2ApplicationListedAtNextHearingEvent) events.getFirst();

        assertThat(event.getCaseData()).isEqualTo(updatedCaseData);
        assertThat(event.getSelectedAdditionalApplicationBundle())
            .isEqualTo(reviewedApplication);
        assertThat(event.getOrderTitle()).isEqualTo(orderTitle);
    }
}
