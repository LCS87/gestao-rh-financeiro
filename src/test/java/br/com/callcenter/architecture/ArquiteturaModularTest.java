package br.com.callcenter.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.RestController;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Regras estruturais do monolito modular.
 *
 * <p>O núcleo ({@code core}) não pode conhecer módulos de negócio; controllers
 * não acessam repositórios diretamente (exceto a auditoria legada, candidata a
 * refatoração); módulos não falam diretamente com bancos externos/MySQL nem
 * reintroduzem RabbitMQ; e {@code modulorh} não depende dos demais módulos.</p>
 */
class ArquiteturaModularTest {

    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("br.com.callcenter");

    @Test
    void coreNaoDependeDeModulosDeNegocio() {
        ArchRule regra = noClasses()
                .that().resideInAPackage("br.com.callcenter.core..")
                .should().dependOnClassesThat().resideInAPackage("br.com.callcenter.modulo*..")
                .allowEmptyShould(true);

        regra.check(CLASSES);
    }

    @Test
    void controllersNaoAcessamRepositoriosDiretamente() {
        ArchRule regra = noClasses()
                .that().areAnnotatedWith(RestController.class)
                .and().doNotHaveFullyQualifiedName("br.com.callcenter.core.api.AuditoriaController")
                .should().dependOnClassesThat().resideInAPackage("..repository..")
                .allowEmptyShould(true);

        regra.check(CLASSES);
    }

    @Test
    void modulosNaoAcessamBancosExternosDiretamente() {
        ArchRule regra = noClasses()
                .that().resideInAPackage("br.com.callcenter.modulo*..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "java.sql..",
                        "javax.sql..",
                        "com.mysql..",
                        "org.mariadb..",
                        "org.postgresql..",
                        "org.springframework.jdbc..")
                .allowEmptyShould(true);

        regra.check(CLASSES);
    }

    @Test
    void modulorhNaoDependeDosDemaisModulos() {
        ArchRule regra = noClasses()
                .that().resideInAPackage("br.com.callcenter.modulorh..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "br.com.callcenter.modulofinanceiro..",
                        "br.com.callcenter.moduloclientes..",
                        "br.com.callcenter.modulooperacao..",
                        "br.com.callcenter.modulorelatorios..",
                        "br.com.callcenter.modulocomissoes..",
                        "br.com.callcenter.modulo_comissoes..",
                        "br.com.callcenter.moduloanalytics..")
                .allowEmptyShould(true);

        regra.check(CLASSES);
    }

    @Test
    void rabbitMqNaoDeveSerReintroduzido() {
        ArchRule regra = noClasses()
                .that().resideInAPackage("br.com.callcenter..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "com.rabbitmq..",
                        "org.springframework.amqp..")
                .allowEmptyShould(true);

        regra.check(CLASSES);
    }
}
