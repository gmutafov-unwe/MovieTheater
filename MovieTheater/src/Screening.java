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

    public Movie getMovie() {
        return movie;
    }

    public String getScreeningTime() {
        return screeningTime;
    }

    public int getHallNumber() {
        return hallNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public int getSeatsCount() {
        return seatsCount;
    }

}
