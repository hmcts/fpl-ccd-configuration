package uk.gov.hmcts.reform.fpl.handlers.cmo;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import uk.gov.hmcts.reform.fpl.events.cmo.C2ApplicationListedAtNextHearingEvent;
import uk.gov.hmcts.reform.fpl.model.CaseData;
import uk.gov.hmcts.reform.fpl.model.notify.cmo.C2ApplicationListedAtNextHearingTemplate;
import uk.gov.hmcts.reform.fpl.service.email.NotificationService;
import uk.gov.hmcts.reform.fpl.service.email.content.cmo.C2ApplicationListedAtNextHearingContentProvider;

import static uk.gov.hmcts.reform.fpl.NotifyTemplates.C2_APPLICATION_LISTED_AT_NEXT_HEARING_TEMPLATE;

@Service
@RequiredArgsConstructor(onConstructor_ = {@Autowired})
public class C2ApplicationListedAtNextHearingEventHandler {

    private final NotificationService notificationService;
    private final C2ApplicationListedAtNextHearingContentProvider contentProvider;

    @Async
    @EventListener
    public void sendNotificationsToC2Applicant(C2ApplicationListedAtNextHearingEvent event) {
        String recipient = event.getSelectedAdditionalApplicationBundle().getAuthor();

        if (!"HMCTS".equals(recipient)) {
            CaseData caseData = event.getCaseData();

            C2ApplicationListedAtNextHearingTemplate notifyData =
                contentProvider.buildContent(caseData, event.getOrderTitle());

            notificationService.sendEmail(
                C2_APPLICATION_LISTED_AT_NEXT_HEARING_TEMPLATE,
                recipient,
                notifyData,
                caseData.getId());
        }
    }
}
