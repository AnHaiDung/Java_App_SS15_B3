1. I/O
   - Input:
     + status (String): Trạng thái đơn hàng cần lọc (Ví dụ: PENDING, SHIPPING, ALL). 
     + page (int): Số thứ tự trang người dùng muốn xem (Bắt đầu từ 0). 
     + sortBy (String): Tên trường dữ liệu dùng để sắp xếp (Ví dụ: orderDate, totalAmount). 
     + direction (String): Hướng sắp xếp, nhận giá trị asc (tăng dần) hoặc desc (giảm dần)
   - Output:
     + orderPage (Page): Đối tượng quan trọng nhất, chứa:
       - Danh sách 10 đơn hàng của trang hiện tại. 
       - totalPages: Tổng số trang (dùng để vẽ các nút bấm 1, 2, 3...). 
       - number: Số trang hiện tại. 
     + currentStatus, currentSortBy, currentDirection: Gửi ngược lại các tham số này để giao diện giữ đúng trạng thái của thẻ <select> và các liên kết sắp xếp sau khi trang tải lại. 
2. Đề xuất giải pháp:
   - Pageable (Interface): Dùng để truyền thông tin về số trang và kích thước trang (size = 10) từ Service xuống Repository. 
   - PageRequest (Class): Sử dụng phương thức PageRequest.of(page, size, sort) để khởi tạo đối tượng cụ thể cho Pageable. 
   - Sort (Class): Dùng để định nghĩa tiêu chí sắp xếp động dựa trên tham số sortBy và direction. 
   - Page<T> (Interface): Kiểu dữ liệu trả về của Repository. Nó không chỉ chứa danh sách kết quả mà còn tự động thực hiện một câu lệnh COUNT để tính toán tổng số trang, giúp chúng ta không cần viết SQL thủ công.
3. luồng xử lý:
   - Trình duyệt (Browser): Người dùng thay đổi Filter hoặc bấm chuyển trang. URL được gửi lên có dạng: /orders?page=2&status=CANCELLED&sortBy=totalAmount. 
   - Controller: Tiếp nhận các tham số từ URL. Nếu tham số trống, Controller gán các giá trị mặc định (page=0, sortBy=orderDate). Gọi xuống tầng Service. 
   - Service (Xử lý bẫy lỗi):
   - Kiểm tra sortBy: Nếu người dùng nhập tên cột lạ, gán lại về orderDate. 
   - Kiểm tra page: Nếu page < 0, gán về 0. 
   - Khởi tạo Pageable và gọi Repository. 
   - Repository: Thực thi truy vấn SQL có kèm LIMIT và OFFSET để lấy đúng 10 bản ghi và tính tổng số trang. 
   - Service (Hậu xử lý): Nếu kết quả trả về cho thấy số trang người dùng nhập vượt quá tổng số trang hiện có, Service sẽ thực hiện truy vấn lại để lấy dữ liệu của trang cuối cùng (Tránh lỗi hiển thị trang trắng). 
   - Controller (Model Binding): Nhận đối tượng Page<Order> từ Service, đẩy vào Model cùng các thông số trạng thái hiện tại. Giao diện (View): Hiển thị bảng dữ liệu đơn hàng và vẽ các nút bấm chuyển trang dựa trên metadata trong đối tượng Page.