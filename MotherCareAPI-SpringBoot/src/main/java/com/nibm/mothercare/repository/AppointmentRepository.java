package com.nibm.mothercare.repository;

import com.nibm.mothercare.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {
    List<Appointment> findByDoctorId(Integer doctorId);
    List<Appointment> findByMotherId(Integer motherId);
    List<Appointment> findByDoctorIdOrderByAppointmentDateDescAppointmentTimeDesc(Integer doctorId);
    List<Appointment> findAllByOrderByAppointmentDateDescAppointmentTimeDesc();
    long countByStatus(String status);
}
