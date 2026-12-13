public class Screening {
    private int id;
    private Movie movie;
    private String screeningTime;
    private int hallNumber;
    private String customerName;
    private int seatsCount;

    public Screening(int id, Movie movie, String screeningTime, int hallNumber, String customerName, int seatsCount) {
        this.id = id;
        this.movie = movie;
        this.screeningTime = screeningTime;
        this.hallNumber = hallNumber;
        this.customerName = customerName;
        this.seatsCount = seatsCount;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Movie getMovie() {
        return movie;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    public String getScreeningTime() {
        return screeningTime;
    }

    public void setScreeningTime(String screeningTime) {
        this.screeningTime = screeningTime;
    }

    public int getHallNumber() {
        return hallNumber;
    }

    public void setHallNumber(int hallNumber) {
        this.hallNumber = hallNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public int getSeatsCount() {
        return seatsCount;
    }

    public void setSeatsCount(int seatsCount) {
        this.seatsCount = seatsCount;
    }
}