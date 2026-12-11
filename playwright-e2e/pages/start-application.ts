import { type Page, type Locator, expect } from "@playwright/test";
import {BasePage} from "./base-page";
import {urlConfig} from "../settings/urls";
import config from "../settings/test-docs/config";

export class StartApplication extends BasePage {
    readonly addApplicationDetailsHeading: Locator;
    readonly ordersAndDirectionsSoughtLink: Locator;
    readonly factorsAffectingParentingLink: Locator;
    readonly hearingUrgencyLink: Locator;
    readonly groundsForTheApplicationLink: Locator;
    readonly riskAndHarmToChildrenLink: Locator;
    readonly hearingUrgencyHeader: Locator;
    readonly groundsForTheApplicationHeading: Locator;
    readonly groundsForTheApplicationHasBeenUpdatedCompleted: Locator;
    readonly allocationProposalCompleted: Locator;
    readonly allocationProposalLink: Locator;
    readonly allocationProposalHeading: Locator;
    readonly addApplicationDocsHeading: Locator;
    readonly uploadDocumentsLink: Locator;
    readonly upLoadDocsInProgress: Locator;
    readonly applicantDetailsLink: Locator;
    readonly childDetailsLink: Locator;
    readonly childDetailsUpdated: Locator;
    readonly respondentsDetailsLink: Locator;
    readonly applicantDetailsUpdated: Locator;
    readonly welshLanguageRequirements: Locator;
    readonly welshLanguageReqCompleted: Locator;
    readonly otherProceedingsLink: Locator;
    readonly internationalElementsHeading: Locator;
    readonly courtServices: Locator;
    readonly submitApplicationLink: Locator;
    readonly otherPeopleInCaseLink: Locator;
    readonly returnApplicationLink: Locator;
    readonly  ordersAndDirectionsSoughtCompletedStatus: Locator;
    readonly childDetailsHeading: Locator;
    readonly applicantDetailsHeading: Locator;

    // readonly logExpertReportLink: Locator;
    public constructor(page: Page) {
        super(page);
        this.addApplicationDetailsHeading = page.getByRole("heading", { name: "Add application details", });
        this.ordersAndDirectionsSoughtLink = page.getByRole("heading", { name: "Orders and directions sought", });
        this.factorsAffectingParentingLink = page.getByRole("heading", { name: "Factors affecting parenting", });
        this.hearingUrgencyLink = page.getByRole("link", { name: "Hearing urgency", });
        this.hearingUrgencyHeader = page.getByRole("heading", { name: "Hearing urgency", });
        this.groundsForTheApplicationLink = page.getByRole("link", { name: "Grounds for the application", });
        this.groundsForTheApplicationHeading = page.getByRole("heading", { name: "Grounds for the application", });
        this.groundsForTheApplicationHasBeenUpdatedCompleted = page.getByText('Orders and directions soughtCompleted');
        this.allocationProposalCompleted = page.getByText('Allocation proposalCompleted');
        this.allocationProposalHeading = page.getByRole("group", { name: "Allocation proposal" }).getByRole("heading");
        this.riskAndHarmToChildrenLink = page.getByRole("link", { name: "Risk and harm to children", });
        this.allocationProposalLink = page.getByRole("link", { name: "Allocation proposal", });
        this.uploadDocumentsLink = page.getByRole("link", { name: "Upload documents", });
        this.addApplicationDocsHeading = page.getByRole("heading", { name: "Application documents", });
        this.upLoadDocsInProgress = page.getByText('Upload documentsCompleted');
        this.applicantDetailsLink = page.getByRole('link', { name: 'Applicant\'s details' });
        this.respondentsDetailsLink = page.getByRole('link', { name: 'Respondents\' details' });
        this.applicantDetailsUpdated = page.getByText('Applicant\'s detailsCompleted');
        this.childDetailsLink = page.getByRole("link", { name: 'Child\'s details' });
        this.respondentsDetailsLink = page.getByRole('link', { name: 'Respondents\' details' });
        this.childDetailsUpdated = page.getByText('Child\'s detailsCompleted');
        this.welshLanguageRequirements = page.getByRole('link', { name: 'Welsh language requirements' });
        this.welshLanguageReqCompleted = page.getByText('Welsh language requirementsCompleted');
        this.internationalElementsHeading = page.getByRole('link', { name: 'International element' });
        this.submitApplicationLink = page.getByRole('link', { name: 'Submit application' })
        this.otherProceedingsLink = page.getByRole('link', { name: "Other Proceedings", });
        this.courtServices = page.getByRole('link', { name: 'Court services'});
        this.otherPeopleInCaseLink = page.getByRole('link', { name: 'Other people in the case' }) ;
        this.returnApplicationLink = page.getByRole('link', { name: 'Return application'});
        this.ordersAndDirectionsSoughtCompletedStatus = page.getByText('Orders and directions soughtCompleted');
        this.childDetailsHeading = page.getByRole("heading", { name: "Child's details", });
        this.applicantDetailsHeading = page.getByRole("heading", { name: "Applicant's details", });
    }

    async groundsForTheApplication() {
        await expect(this.groundsForTheApplicationLink).toBeVisible();
        await this.gotoNextStep('Grounds for the application');

    }

    async groundsForTheApplicationHasBeenUpdated() {
        await expect(this.groundsForTheApplicationHasBeenUpdatedCompleted).toBeVisible();
    }

    async hearingUrgency() {

       await  expect(this.hearingUrgencyLink).toBeVisible();
       await this.gotoNextStep('Hearing urgency');

    }

    async riskAndHarmToChildren() {
        await expect(this.riskAndHarmToChildrenLink).toBeVisible();
        await this.riskAndHarmToChildrenLink.click();
    }

    async addApplicationDocuments(): Promise<void> {
        await expect(this.uploadDocumentsLink).toBeVisible();
        await this.gotoNextStep('Application documents');
    }

    async addApplicationDocumentsInProgress() {
        await expect(this.upLoadDocsInProgress).toBeVisible();
    }

    async applicantDetails(): Promise<void> {
        await expect(this.applicantDetailsLink).toBeVisible();
        await this.gotoNextStep('Applicant\'s details');
        // await expect(this.applicantDetailsHeading).toBeVisible();
    }

    async applicantDetailsHasBeenUpdated() {
        await expect(this.applicantDetailsUpdated).toBeVisible();
    }

    async childDetails() {
        await expect(this.childDetailsLink).toBeVisible();
        await this.gotoNextStep('Child\'s details');
        await expect(this.childDetailsHeading).toBeVisible();
    }

    async childDetailsHasBeenUpdated() {
        await expect(this.childDetailsUpdated).toBeVisible();
    }

    async respondentDetails() {
        await expect(this.respondentsDetailsLink).toBeVisible();
        await this.gotoNextStep('Respondents\' details');
    }

    async allocationProposal() {
        await expect(this.allocationProposalLink).toBeVisible();
        await this.gotoNextStep('Allocation proposal');
    }

    async allocationProposalHasBeenUpdated() {
        await expect(this.allocationProposalCompleted).toBeVisible();
    }

    async otherProceedingsNeeded() {
        await this.otherProceedingsLink.click();
    }

    async welshLanguageReq() {
        await this.welshLanguageRequirements.click();
    }

    async welshLanguageReqUpdated() {
        await expect(this.welshLanguageReqCompleted).toBeVisible();
    }

    async internationalElementReqUpdated() {
        await expect(this.internationalElementsHeading).toBeVisible();
        await this.internationalElementsHeading.click();
    }

    async courtServicesReqUpdated() {
        await expect(this.courtServices).toBeVisible();
        await this.courtServices.click();
    }

    async addOtherPeopleInCase() {
        await expect(this.otherPeopleInCaseLink).toBeVisible();
        await this.otherPeopleInCaseLink.click();
    }

    async returnApplication() {
        await expect(this.returnApplicationLink).toBeVisible();
        await this.returnApplicationLink.click();
    }

    async submitCase() {
        await expect(this.submitApplicationLink).toBeVisible();
        await this.gotoNextStep('Submit application');
    }
}
