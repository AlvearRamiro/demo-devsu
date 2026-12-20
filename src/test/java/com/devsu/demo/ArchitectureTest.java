package com.devsu.demo;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.type;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.springframework.stereotype.Service;

@AnalyzeClasses(packages = "com.devsu.demo", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule domainDependsOnNothingElse = noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "..application..", "..infrastructure..", "..presentation..", "org.springframework..", "jakarta..");

    @ArchTest
    static final ArchRule applicationDoesNotDependOnOuterLayers =
            noClasses().that().resideInAPackage("..application..")
                    .should().dependOnClassesThat().resideInAnyPackage("..infrastructure..", "..presentation..", "jakarta..");

    @ArchTest
    static final ArchRule applicationUsesSpringOnlyForServicesAndTransactions =
            noClasses().that().resideInAPackage("..application..")
                    .should().dependOnClassesThat(resideInAPackage("org.springframework..")
                            .and(not(type(Service.class)))
                            .and(not(resideInAPackage("org.springframework.transaction.annotation"))));

    @ArchTest
    static final ArchRule presentationDoesNotDependOnInfrastructure =
            noClasses().that().resideInAPackage("..presentation..")
                    .should().dependOnClassesThat().resideInAPackage("..infrastructure..");

    @ArchTest
    static final ArchRule accountDoesNotDependOnCustomer = noClasses().that().resideInAPackage("com.devsu.demo.account..")
            .should().dependOnClassesThat().resideInAPackage("com.devsu.demo.customer..");

    @ArchTest
    static final ArchRule customerDoesNotDependOnAccount = noClasses().that().resideInAPackage("com.devsu.demo.customer..")
            .should().dependOnClassesThat().resideInAPackage("com.devsu.demo.account..");

    @ArchTest
    static final ArchRule reportDoesNotDependOnOtherModules = noClasses().that().resideInAPackage("com.devsu.demo.report..")
            .should().dependOnClassesThat().resideInAnyPackage("com.devsu.demo.account..", "com.devsu.demo.customer..");

    @ArchTest
    static final ArchRule otherModulesDoNotDependOnReport = noClasses()
            .that().resideInAnyPackage("com.devsu.demo.account..", "com.devsu.demo.customer..")
            .should().dependOnClassesThat().resideInAPackage("com.devsu.demo.report..");

    @ArchTest
    static final ArchRule onlyMessagingUsesMessageFormats = noClasses()
            .that().resideOutsideOfPackage("..infrastructure.messaging..")
            .should().dependOnClassesThat().resideInAPackage("..infrastructure.messaging..dto..");

    @ArchTest
    static final ArchRule infrastructureDoesNotDependOnPresentation =
            noClasses().that().resideInAPackage("..infrastructure..")
                    .should().dependOnClassesThat().resideInAPackage("..presentation..");
}
