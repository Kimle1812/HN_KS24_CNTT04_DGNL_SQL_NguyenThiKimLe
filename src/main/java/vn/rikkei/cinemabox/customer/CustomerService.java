package vn.rikkei.cinemabox.customer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.cinemabox.common.BadRequestException;
import vn.rikkei.cinemabox.common.ConflictException;
import vn.rikkei.cinemabox.common.PageResponse;
import vn.rikkei.cinemabox.common.ResourceNotFoundException;

@Service
public class CustomerService {

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 5;
    private static final int MAX_SIZE = 20;

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponse create(CreateCustomerRequest req) {
        if (customerRepository.existsByEmail(req.email())) {
            throw new ConflictException("Email đã tồn tại: " + req.email());
        }
        Customer customer = new Customer();
        customer.setFullName(req.fullName().trim());
        customer.setEmail(req.email().trim());
        customer.setPhone(req.phone());
        if (req.memberLevel() != null && !req.memberLevel().isBlank()) {
            customer.setMemberLevel(req.memberLevel());
        }
        return CustomerResponse.from(customerRepository.save(customer));
    }

    @Transactional(readOnly = true)
    public CustomerResponse getById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng id=" + id));
        return CustomerResponse.from(customer);
    }

    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> list(Integer page, Integer size) {
        int p = page == null ? DEFAULT_PAGE : page;
        int s = size == null ? DEFAULT_SIZE : size;
        if (p < 0 || s < 1 || s > MAX_SIZE) {
            throw new BadRequestException("page phải >= 0 và size trong khoảng 1 đến " + MAX_SIZE);
        }
        Pageable pageable = PageRequest.of(p, s, Sort.by("createdAt").descending());
        Page<CustomerResponse> result = customerRepository.findAll(pageable)
                .map(CustomerResponse::from);
        return PageResponse.from(result);
    }
}
