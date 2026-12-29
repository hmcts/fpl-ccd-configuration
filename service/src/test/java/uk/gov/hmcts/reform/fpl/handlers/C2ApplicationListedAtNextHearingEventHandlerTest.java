package uk.gov.hmcts.reform.fpl.handlers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.hmcts.reform.fpl.events.cmo.C2ApplicationListedAtNextHearingEvent;
import uk.gov.hmcts.reform.fpl.handlers.cmo.C2ApplicationListedAtNextHearingEventHandler;
import uk.gov.hmcts.reform.fpl.model.CaseData;
import uk.gov.hmcts.reform.fpl.model.common.AdditionalApplicationsBundle;
import uk.gov.hmcts.reform.fpl.model.notify.cmo.C2ApplicationListedAtNextHearingTemplate;
import uk.gov.hmcts.reform.fpl.service.email.NotificationService;
import uk.gov.hmcts.reform.fpl.service.email.content.cmo.C2ApplicationListedAtNextHearingContentProvider;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static uk.gov.hmcts.reform.fpl.NotifyTemplates.C2_APPLICATION_LISTED_AT_NEXT_HEARING_TEMPLATE;

@ExtendWith(MockitoExtension.class)
class C2ApplicationListedAtNextHearingEventHandlerTest {

    @Mock
    private NotificationService notificationService;

    @Mock
    private C2ApplicationListedAtNextHearingContentProvider contentProvider;

    @InjectMocks
    private C2ApplicationListedAtNextHearingEventHandler underTest;

    @Test
    void shouldNotifyApplicationAuthorWhenListedAtNextHearing() {
        final CaseData caseData = CaseData.builder()
            .id(12345L)
            .build();
        final String orderTitle = "Next hearing test order";

        final C2ApplicationListedAtNextHearingTemplate content =
            C2ApplicationListedAtNextHearingTemplate.builder()
                .orderList(orderTitle)
                .build();

        final C2ApplicationListedAtNextHearingEvent event =
            C2ApplicationListedAtNextHearingEvent.builder()
                .caseData(caseData)
                .selectedAdditionalApplicationBundle(
                    AdditionalApplicationsBundle.builder()
                        .author("applicant@example.com")
                        .build())
                .orderTitle(orderTitle)
                .build();

        when(contentProvider.buildContent(caseData, orderTitle))
            .thenReturn(content);

        underTest.sendNotificationsToC2Applicant(event);

        verify(notificationService).sendEmail(
            C2_APPLICATION_LISTED_AT_NEXT_HEARING_TEMPLATE,
            "applicant@example.com",
            content,
            caseData.getId());
    }

    @Test
    void shouldNotNotifyWhenApplicationWasUploadedByHmcts() {
        final C2ApplicationListedAtNextHearingEvent event =
            C2ApplicationListedAtNextHearingEvent.builder()
                .selectedAdditionalApplicationBundle(
                    AdditionalApplicationsBundle.builder()
                        .author("HMCTS")
                        .build())
                .build();

        underTest.sendNotificationsToC2Applicant(event);

        verifyNoInteractions(contentProvider, notificationService);
    }
}
