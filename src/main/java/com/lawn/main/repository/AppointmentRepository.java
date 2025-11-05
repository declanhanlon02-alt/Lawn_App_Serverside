package com.lawn.main.repository;


import com.lawn.main.model.Appointment;
import com.lawn.main.model.AppointmentStatus;
import com.lawn.main.model.Employee;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {

	List<Appointment> findByCustomerCustomerIdAndScheduledDateBeforeOrderByScheduledDateDesc(Integer customerId,
			LocalDateTime now);

	List<Appointment> findByCustomerCustomerIdAndScheduledDateGreaterThanEqualOrderByScheduledDateAsc(
			Integer customerId, LocalDateTime now);

	List<Appointment> findByCustomerUserUserIdAndScheduledDateBeforeOrderByScheduledDateDesc(Integer userId,
			LocalDateTime before);

	List<Appointment> findByCustomerUserUserIdAndScheduledDateAfterOrderByScheduledDateAsc(Integer userId,
			LocalDateTime after);

	List<Appointment> findAllByEmployee_User_UsernameAndScheduledDateBetweenOrderByScheduledDateAsc(String username,
			LocalDateTime startDate, LocalDateTime endDate);

	List<Appointment> findByScheduledDate(LocalDateTime scheduledDate);

	@Query("SELECT a FROM Appointment a WHERE a.scheduledDate BETWEEN :startOfDay AND :endOfDay")
	List<Appointment> findByDate(@Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);

	boolean existsByEmployeeAndScheduledDateBetween(Employee employee, LocalDateTime start, LocalDateTime end);

	List<Appointment> findByStatusOrderByScheduledDate(AppointmentStatus status);
	
	@Query("select a from Appointment a where a.status = :st order by a.scheduledDate")
	List<Appointment> findByStatus(@Param("st") AppointmentStatus st);

	List<Appointment> findByCustomer_User_UserId(Integer userId);
	
    
    @Query("""
           select a from Appointment a
           where a.employee.employeeId = :empId
             and a.scheduledDate between :start and :end
           """)
    List<Appointment> week(@Param("empId") Integer empId,
                           @Param("start") LocalDateTime start,
                           @Param("end")   LocalDateTime end);

    
    @Query("""
           select count(a) > 0 from Appointment a
           where a.employee.employeeId = :empId
             and a.scheduledDate = :slot
           """)
    boolean existsAtSlot(@Param("empId") Integer empId,
                         @Param("slot")  LocalDateTime slot);
	
}
