package ma.enset.banque.beneficiary.service;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class BeneficiaryMcpTools {
    private final BeneficiaryService service;

    public BeneficiaryMcpTools(BeneficiaryService service) {
        this.service = service;
    }

    @Bean
    ToolCallbackProvider beneficiaryTools() {
        return MethodToolCallbackProvider.builder().toolObjects(this).build();
    }

    @Tool(name = "list_beneficiaries", description = "Consulte les bénéficiaires")
    public String list() {
        return service.list().stream()
            .map(person -> person.getFirstName() + " " + person.getLastName() + " (" + person.getPersonType() + ")")
            .collect(java.util.stream.Collectors.joining("\n"));
    }
}
