package coms309.people;

public class Book {

    boolean checkedOut;
    String title;
    int pageCount;
    String difficulty;

    public Book(String title, int pageCount, String difficulty){
        this.checkedOut = false;
        this.title = title;
        this.pageCount = pageCount;
        this.difficulty = difficulty;
    }

    public String getTitle() {
        return title;
    }

    public boolean isCheckedOut(){
        return checkedOut;
    }

    public void checkOut() {
        checkedOut = true;
    }

    public void bookReturn() {
        checkedOut = false;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public int getPageCount() {
        return pageCount;
    }

    @Override
    public String toString() {
        return "Title: " + title + "\n" +
                "Checked Out?" + isCheckedOut() + "\n"
                + "Page Count: " + pageCount + "\n" +
                "Difficulty: " + difficulty;
    }
}
