package uk.gov.hmcts.reform.fpl.events.cmo;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import uk.gov.hmcts.reform.fpl.model.CaseData;
import uk.gov.hmcts.reform.fpl.model.common.AdditionalApplicationsBundle;

@Getter
@RequiredArgsConstructor
@Builder(toBuilder = true)
public class C2ApplicationListedAtNextHearingEvent implements ReviewCMOEvent {
    private final CaseData caseData;
    private final AdditionalApplicationsBundle selectedAdditionalApplicationBundle;
    private final String orderTitle;
}
