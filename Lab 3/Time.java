public class Time {
    int hour, min, sec;

    {
        System.out.println("initialzation block");
    }

    Time(int hour, int min, int sec) {
    if (hour >= 0 && hour < 60 && min >= 0 && min < 60 && sec >= 0 && sec < 60 )
    {
    this.hour = hour;
    this.min = min;
    this.sec = sec;
    } else {
    System.out.println("invalid time");
    }

    }

    // Time(int h, int m, int s) {
    //     if (h >= 0 && h < 60 && m >= 0 && m < 60 && s >= 0 && s < 60) {
    //         hour = h;
    //         min = m;
    //         sec = s;
    //     } else {
    //         System.out.println("invalid time");
    //     }

    // }

    void display_time() {
        System.out.printf("Time is: %s:%s:%s\n", hour, min, sec);
    }

}