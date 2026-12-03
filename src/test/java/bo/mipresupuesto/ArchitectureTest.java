package bo.mipresupuesto;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;

@AnalyzeClasses(packages = "bo.mipresupuesto", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {
    @ArchTest
    static final ArchRule domain_is_independent = ArchRuleDefinition.classes()
            .that().resideInAPackage("..domain..").should().onlyDependOnClassesThat()
            .resideInAnyPackage("java..", "..domain..");

    @ArchTest
    static final ArchRule application_uses_only_inner_layers = ArchRuleDefinition.classes()
            .that().resideInAPackage("..application..").should().onlyDependOnClassesThat()
            .resideInAnyPackage("java..", "..domain..", "..application..");

    @ArchTest
    static final ArchRule adapters_do_not_depend_on_infrastructure = ArchRuleDefinition.noClasses()
            .that().resideInAPackage("..adapters..").should().dependOnClassesThat()
            .resideInAPackage("..infrastructure..");
}
