package stephaine.util;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.stream.Collectors;

public class SqlStrUtil {

    private SqlStrUtil() {
    }

    public static String cleanSqlStr(String sql) {
        sql = Arrays.stream(sql.split("\n"))
                .filter(s -> !s.trim().startsWith("--"))
                .map(s -> {
                    int index = s.lastIndexOf("--");
                    if (index > 0 && s.charAt(index - 1) != '\'') {
                        s = s.substring(0, index).trim();
                    }
                    return s;
                })
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.joining("\n"));
        return sql.endsWith(";") ? sql.substring(0, sql.length() - 1) : sql;
    }
}
