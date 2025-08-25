package medic_appointment_app.schedule;

import com.clinic.medic_appointment_app.doctor.DoctorProfileDO;
import com.clinic.medic_appointment_app.doctor.DoctorProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DoctorScheduleServiceImpl implements DoctorScheduleService {

    private final DoctorScheduleRepository repository;
    private final DoctorProfileRepository doctorRepository;

    @Override
    public List<DoctorScheduleDO> generateNext5DaysSlotsForAllDoctors(List<Long> doctorIds) {
        LocalDate today = LocalDate.now();
        repository.deleteByDateBefore(today);
        List<DoctorScheduleDO> createdSlots = new ArrayList<>();
        for (Long doctorId : doctorIds) {
            DoctorProfileDO doctor = doctorRepository.findById(doctorId)
                    .orElseThrow(() -> new RuntimeException("Doctor not found"));
            for (int i = 1; i <= 5; i++) {
                LocalDate date = today.plusDays(i);
                if (date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY)
                    continue;
                LocalTime start = LocalTime.of(9, 0);
                LocalTime end = LocalTime.of(17, 0);
                while (start.isBefore(end)) {
                    LocalTime slotStart = start;
                    boolean exists = repository.findByDoctor_IdAndDate(doctor.getId(), date)
                            .stream()
                            .anyMatch(slot -> slot.getStartTime().equals(slotStart));
                    if (!exists) {
                        DoctorScheduleDO newSlot = DoctorScheduleDO.builder()
                                .doctor(doctor)
                                .date(date)
                                .startTime(slotStart)
                                .endTime(slotStart.plusMinutes(30))
                                .available(true)
                                .booked(false)
                                .build();
                        repository.save(newSlot);
                        createdSlots.add(newSlot);
                    }
                    start = start.plusMinutes(30);
                }
            }
        }
        return createdSlots;
    }

    @Override
    public Optional<DoctorScheduleDO> getSlotById(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<DoctorScheduleDO> getAvailableSlots(Long doctorId, LocalDate date) {
        return repository.findByDoctor_IdAndDateAndBookedFalse(doctorId, date); // modificat
    }

    @Override
    public List<LocalTime> getTakenTimes(Long doctorId, LocalDate date) {
        return repository.findByDoctor_IdAndDate(doctorId, date) // modificat
                .stream()
                .filter(DoctorScheduleDO::isBooked)
                .map(DoctorScheduleDO::getStartTime)
                .toList();
    }

    @Override
    public List<DoctorScheduleDO> getScheduleByDoctor(Long doctorId) {
        LocalDate today = LocalDate.now();
        return repository.findByDoctor_IdAndDateAfter(doctorId, today);
    }

    @Override
    public Optional<DoctorScheduleDO> getScheduleByDoctorAndStartTime(Long doctorId, LocalTime startTime) {
        return repository.findByDoctor_IdAndStartTime(doctorId, startTime);
    }

    @Override
    public DoctorScheduleDO saveSchedule(DoctorScheduleDO schedule) {
        return repository.save(schedule);
    }
}
