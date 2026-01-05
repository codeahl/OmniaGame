package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
class WelcomeController {

    @GetMapping("/")
    public String welcome() {
        return "Testing, Testing: Hello and welcome to COMS 309";
    }

    @GetMapping("/welcome/{name}")
    public String welcomeName(@PathVariable String name) {
        return "Testing, Testing: Hello and welcome to COMS 309: " + name;
    }

    @GetMapping("/math/square/{number}")
    public String squareNumber(@PathVariable int number) {
        int result = number * number;
        return "The square of " + number + " is: " + result;
    }
}