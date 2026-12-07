package ma.enset.banque.transfer.service;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class TransferMcpTools {
    private final TransferService service;

    public TransferMcpTools(TransferService service) {
        this.service = service;
    }

    @Bean
    ToolCallbackProvider transferTools() {
        return MethodToolCallbackProvider.builder().toolObjects(this).build();
    }

    @Tool(name = "list_transfers", description = "Consulte les virements et leur état")
    public String list() {
        return service.list().stream()
            .map(transfer -> transfer.getAmount() + " DH · " + transfer.getStatus() + " · " + transfer.getDate())
            .collect(java.util.stream.Collectors.joining("\n"));
    }
}
