package com.busondemand.backend.identity;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

@SpringBootTest
class IdentityApplicationTests {
		private static final String BASE_PACKAGE = "com.busondemand.identity";

		@Test
		void domainShouldNotDependOnApplicationInfrastructureOrFrameworks() {
			JavaClasses classes = importClasses();

			ArchRule rule = noClasses()
					.that().resideInAPackage(BASE_PACKAGE + ".domain..")
					.should().dependOnClassesThat().resideInAnyPackage(
							BASE_PACKAGE + ".application..",
							BASE_PACKAGE + ".infrastructure..",
							"org.springframework..",
							"jakarta.persistence..",
							"jakarta.servlet.."
					);

			rule.check(classes);
		}

		@Test
		void applicationShouldNotDependOnInfrastructure() {
			JavaClasses classes = importClasses();

			ArchRule rule = noClasses()
					.that().resideInAPackage(BASE_PACKAGE + ".application..")
					.should().dependOnClassesThat().resideInAnyPackage(
							BASE_PACKAGE + ".infrastructure..",
							"jakarta.servlet.."
					);

			rule.check(classes);
		}

		@Test
		void infrastructureShouldStayWithinAllowedPackages() {
			JavaClasses classes = importClasses();

			ArchRule rule = classes()
					.that().resideInAPackage(BASE_PACKAGE + ".infrastructure..")
					.should().onlyDependOnClassesThat().resideInAnyPackage(
							BASE_PACKAGE + "..",
							"com.busondemand.shared..",
							"java..",
							"jakarta..",
							"org.springframework..",
							"io.jsonwebtoken..",
							"org.slf4j.."
					);

			rule.check(classes);
		}

		@Test
		void topLevelModulePackagesShouldBeFreeOfCycles() {
			JavaClasses classes = importClasses();

			ArchRule rule = slices()
					.matching(BASE_PACKAGE + ".(*)..")
					.should().beFreeOfCycles();

			rule.check(classes);
		}

		private JavaClasses importClasses() {
			return new ClassFileImporter().importPackages(BASE_PACKAGE);
		}
}
