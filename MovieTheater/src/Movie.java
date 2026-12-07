public class Movie {
    private String title;
    private String genre;
    private double duration;
    private int ageRestriction;
    private double rating;

    public Movie(String title, String genre, double duration, int ageRestriction, double rating) {
        this.title = title;
        this.genre = genre;
        this.duration = duration;
        this.ageRestriction = ageRestriction;
        this.rating = rating;
    }

    public String getTitle() {
        return title;
    }
    public String getGenre() {
        return genre;
    }
    public double getDuration() {
        return duration;
    }
    public int getAgeRestriction() {
        return ageRestriction;
    }
    public double getRating() {
        return rating;
    }

    
}
