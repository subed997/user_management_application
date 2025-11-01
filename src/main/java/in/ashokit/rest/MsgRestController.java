package in.ashokit.rest;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MsgRestController {
    private Logger logger = LoggerFactory.getLogger(MsgRestController.class);

    @GetMapping("/welcome")
    public String getWelcomeMsg() {
        logger.debug("started");
        logger.info("executed");
        String msg = "Welcome to Ashok IT";
        logger.debug("completed");
        logger.warn("warning");
        logger.error("error");
        return msg;
    }
    @GetMapping("/greet")
    public String getGreetMsg() {
        logger.debug("started");
        logger.info("executed");
        String msg = "Good Mrng";
        logger.debug("completed");
        logger.warn("warning");
        logger.error("error");
        return msg;
    }
}
