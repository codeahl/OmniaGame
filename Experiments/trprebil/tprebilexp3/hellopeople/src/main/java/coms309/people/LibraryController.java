package coms309.people;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;


import java.util.HashMap;

/**
 * Controller used to showcase Create and Read from a LIST
 *
 * @author Vivek Bengre
 */

@RestController
public class LibraryController {




    /// Creates List
    HashMap<String, Book> bookList = new  HashMap<>();
    HashMap<String, Book> easyList = new  HashMap<>();
    HashMap<String, Book> hardList = new  HashMap<>();
    HashMap<String, Book> availableList = new  HashMap<>();

    //CRUDL (create/read/update/delete/list)
    // use POST, GET, PUT, DELETE, GET methods for CRUDL



    /// Lists all books
    // THIS IS THE LIST OPERATION
    // Note: To LIST, we use the GET method
    @GetMapping("/list")
    public  HashMap<String,Book> getAllBooks() {
        return bookList;
    }

    @GetMapping("/list/easy")
    public  HashMap<String,Book> getEasyBooks() {
        return easyList;
    }

    @GetMapping("/list/available")
    public  HashMap<String,Book> getAvailableBooks() {
        return availableList;
    }

    @GetMapping("/list/hard")
    public  HashMap<String,Book> getHardBooks() {
        return hardList;
    }

    /// Creates Books
    // THIS IS THE CREATE OPERATION
    // Note: To CREATE we use POST method
    @PostMapping("/book")
    public  String createBook(@RequestBody Book book) {
        System.out.println(book);
        bookList.put(book.getTitle(), book);
        availableList.put(book.getTitle(),book);
        if (book.difficulty.equals("easy")) {
            easyList.put(book.getTitle(), book);
        }
        else if (book.difficulty.equals("hard")) {
            hardList.put(book.getTitle(),book);
        }
        return "New book "+ book.getTitle() + " added";
    }

    /// Returns Book Info (Think Library Website)
    // THIS IS THE READ OPERATION
    // Note: To READ we use GET method
    @GetMapping("/book/{title}")
    public boolean getBook(@PathVariable String title) {
            Book thisBook = bookList.get(title);
            return thisBook.checkedOut;
    }

    /// Changed to involve return and checkout of books
    // THIS IS THE UPDATE OPERATION
    // Note: To UPDATE we use PUT method
    @PutMapping("/book/checkout/{title}")
    public Book checkoutBook(@PathVariable String title) {
        if (bookList.get(title).isCheckedOut()) {
            return null;
        }
        else {
            bookList.get(title).checkOut();
            availableList.remove(title, bookList.get(title));
        }
        return bookList.get(title);
    }

    @PutMapping("/book/return/{title}")
    public Book returnBook(@PathVariable String title) {
        if (bookList.get(title).isCheckedOut()) {
            bookList.get(title).bookReturn();
            availableList.put(title, bookList.get(title));
        }
        else {
            return null;
        }
        return bookList.get(title);
    }


    // THIS IS THE DELETE OPERATION
    // Note: To DELETE we use delete method
    
    @DeleteMapping("/book/{title}")
    public HashMap<String, Book> deleteBook(@PathVariable String title) {
        bookList.remove(title);
        return bookList;
    }
}

