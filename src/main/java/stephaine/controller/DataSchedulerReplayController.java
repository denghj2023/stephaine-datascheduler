package stephaine.controller;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import stephaine.core.Scheduling;
import stephaine.core.SchedulingProvider;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 回放历史数据
 */
@RestController
@RequestMapping(path = "/datascheduler/replay")
@ConditionalOnClass(name = "org.springframework.boot.web.context.WebServerApplicationContext")
public class DataSchedulerReplayController implements ApplicationListener<WebServerInitializedEvent> {

    private static final String CURL = "curl 'localhost:%d/datascheduler/replay?n=%s&s=%s&e=%s'";
    @Resource
    private SchedulingProvider schedulingProvider;
    private int port;

    @GetMapping(path = "/api")
    public String history() {
        return Arrays.stream(schedulingProvider.getScheduling())
                .map(scheduling -> String.format(CURL, port,
                        scheduling.getName(),
                        LocalDate.now().minusDays(30).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                        LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))))
                .collect(Collectors.joining("\t\n"));
    }

    @GetMapping(path = "")
    public Object replay(@RequestParam(name = "n") String scheduleName,
                         @RequestParam(name = "s") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                         @RequestParam(name = "e") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
                         HttpServletResponse resp) throws IOException {
        Scheduling scheduling = schedulingProvider.getScheduling(scheduleName);
        if (scheduling == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body("Scheduling not found.");
        }
        if (endDate.isAfter(LocalDate.now()) || endDate.isBefore(startDate)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body("Invalid date range.");
        }

        // 没有参数，只执行一次
        if (scheduling.getDelayArgs() == null) {
            scheduling.runDelayTask();
            return "SUCCESS";
        }

        // 循环替换参数，执行多次
        return this.replay(scheduling, startDate, endDate, resp);
    }

    Object replay(Scheduling scheduling, LocalDate startDate, LocalDate endDate, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/event-stream");

        while (startDate.isBefore(endDate) || startDate.isEqual(endDate)) {
            String date = startDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            Map<String, String[]> args = new HashMap<>();
            for (Map.Entry<String, String[]> entry : scheduling.getDelayArgs().entrySet()) {
                // 替换参数
                String[] value = Arrays.stream(entry.getValue())
                        .map(arg -> arg.replace("CURRENT_DATE", "'" + date + "'"))
                        .toArray(String[]::new);
                args.put(entry.getKey(), value);
            }
            scheduling.runDelayTask(args);

            resp.getWriter().write(startDate.format(DateTimeFormatter.ISO_LOCAL_DATE) + " is done.\n");
            resp.getWriter().flush();

            startDate = startDate.plusDays(1); // 日期加1
        }

        return "SUCCESS";
    }

    @Override
    public void onApplicationEvent(WebServerInitializedEvent event) {
        this.port = event.getWebServer().getPort();
    }
}
