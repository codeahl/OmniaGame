package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Dictionary;
import java.util.Hashtable;

@RestController
class WelcomeController {

    @GetMapping("/")
    public String welcome() {
        return ("Because no username was provided, we cannot find your student ID. Please try again.");
    }

    @GetMapping("/{name}")
    public String welcome(@PathVariable String name) {
        Dictionary<Integer, String> di = new Hashtable<>();
        di.put(0, "Tristan");
        di.put(1, "Connor");
        di.put(2, "Jacob");
        di.put(3, "Ryan");
        di.put(4, "Michael");
        di.put(5, "Reece");
        int chosenID = 7;
        for (int i = 0; i < 6; i++) {
            if (name.equals(di.get(i))) {
                chosenID = i;
            }
        }
        if (chosenID == 7) {
            return "Name is not in system.";
        }
        else {
            return "ID is " + chosenID;
    }


}}
