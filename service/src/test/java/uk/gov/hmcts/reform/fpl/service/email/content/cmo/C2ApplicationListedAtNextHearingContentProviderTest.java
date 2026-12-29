package uk.gov.hmcts.reform.fpl.service.email.content.cmo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.hmcts.reform.fpl.enums.TabUrlAnchor;
import uk.gov.hmcts.reform.fpl.model.CaseData;
import uk.gov.hmcts.reform.fpl.model.Respondent;
import uk.gov.hmcts.reform.fpl.model.RespondentParty;
import uk.gov.hmcts.reform.fpl.model.notify.cmo.C2ApplicationListedAtNextHearingTemplate;
import uk.gov.hmcts.reform.fpl.service.CaseUrlService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static uk.gov.hmcts.reform.fpl.utils.ElementUtils.element;

@ExtendWith(MockitoExtension.class)
class C2ApplicationListedAtNextHearingContentProviderTest {

    @Mock
    private CaseUrlService caseUrlService;

    @InjectMocks
    private C2ApplicationListedAtNextHearingContentProvider underTest;

    @Test
    void shouldBuildContentForNextHearingNotification() {
        final Long caseId = 1234567890123456L;
        final String caseUrl =
            "https://example.com/cases/case-details/1234567890123456#Orders";
        final String orderTitle =
            "List at next hearing for application date 1 January 2026, 12:00pm";

        final CaseData caseData = CaseData.builder()
            .id(caseId)
            .familyManCaseNumber("FM12345")
            .respondents1(List.of(element(Respondent.builder()
                .party(RespondentParty.builder()
                    .firstName("Alex")
                    .lastName("Smith")
                    .build())
                .build())))
            .build();

        when(caseUrlService.getCaseUrl(caseId, TabUrlAnchor.ORDERS))
            .thenReturn(caseUrl);

        final C2ApplicationListedAtNextHearingTemplate content =
            underTest.buildContent(caseData, orderTitle);

        assertThat(content.getRespondentLastName()).isEqualTo("Smith");
        assertThat(content.getSubjectLineWithHearingDate())
            .isEqualTo("Smith, FM12345");
        assertThat(content.getCaseUrl()).isEqualTo(caseUrl);
        assertThat(content.getOrderList()).isEqualTo(orderTitle);
    }
}
