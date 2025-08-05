package stephaine.support;

import lombok.Data;
import stephaine.core.Command;

/**
 * Simple Command
 */
@Data
public class SimpleCommand implements Command {

    private String name;
    private Object input;
}
