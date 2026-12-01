package vn.rikkei.cinemabox.booking;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API mẫu. Làm các endpoint khác theo đúng cách tổ chức này: controller -> service -> repository, trả DTO. */
@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /** GET /api/bookings/3 — xem chi tiết một vé, mọi trạng thái đều xem được. */
    @GetMapping("/{id}")
    public BookingDetailResponse getById(@PathVariable Long id) {
        return bookingService.getById(id);
    }
}
