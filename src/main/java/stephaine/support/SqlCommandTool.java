package stephaine.support;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;
import stephaine.core.Command;
import stephaine.core.CommandTool;
import stephaine.util.SqlStrUtil;

import javax.annotation.Resource;
import java.util.Arrays;

/**
 * SQL ETL
 */
@Slf4j
public class SqlCommandTool implements CommandTool {

    @Resource
    private JdbcTemplate jdbcTemplate;
    @Resource
    private TransactionTemplate transactionTemplate;

    @Override
    public void execute(Command command, String arg) {
        log.info("Command {} start.", command.getName());
        long start = System.currentTimeMillis();

        try {
            // 拆分sql
            String[] sqlArr = this.splitSqlText((String) command.getInput());

            // 执行sql
            if (sqlArr.length > 1) {
                transactionTemplate.executeWithoutResult(status -> this.update(sqlArr, arg));  // 多段SQL，使用事务
            } else {
                this.update(sqlArr, arg);
            }
        } finally {
            log.info("Command {} Complete in {} ms.", command.getName(), System.currentTimeMillis() - start);
        }
    }

    String[] splitSqlText(String sqlText) {
        if (StringUtils.isBlank(sqlText)) {
            return new String[0];
        }

        return Arrays.stream(sqlText.split(";"))
                .map(SqlStrUtil::cleanSqlStr)
                .filter(StringUtils::isNotBlank)
                .toArray(String[]::new);
    }

    void update(String[] sqlArr, String arg) {
        for (String sql : sqlArr) {
            log.info("> {}", sql.substring(0, Math.min(50, sql.length())).replace("\n", " "));
            log.info(": {}", arg);
            long start = System.currentTimeMillis();

            int rows = 0;
            try {
                String sqlStr;
                // 注入参数
                if (StringUtils.isNotBlank(arg)) {
                    sqlStr = this.injectArgs(sql, arg.split(";")); // 多个参数，使用分号分隔
                } else {
                    sqlStr = sql;
                }

                // 执行SQL
                rows = jdbcTemplate.update(sqlStr);
                log.info("Execute success. Affected rows: {}", rows);
            } catch (Exception e) {
                log.error("Execute error!");
                throw e;
            } finally {
                log.info("Complete in {} ms.", System.currentTimeMillis() - start);
            }
        }
    }

    @Override
    public Class<?> getInputType() {
        return String.class;
    }
}
