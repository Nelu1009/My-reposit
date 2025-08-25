package medic_appointment_app.schedule;

import com.clinic.medic_appointment_app.doctor.DoctorProfileDO;
import com.clinic.medic_appointment_app.doctor.DoctorProfileRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.mockito.MockitoAnnotations.openMocks;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DoctorScheduleServiceImplUnitTest {

    @Mock
    private DoctorScheduleRepository repository;

    @Mock
    private DoctorProfileRepository doctorRepository;

    @InjectMocks
    private DoctorScheduleServiceImpl service;

    @BeforeAll
    void beforeAll() {
        openMocks(this);
    }

    @BeforeEach
    void beforeEach() {
        reset(repository, doctorRepository);
    }

    @Test
    void generateNext5DaysSlotsForAllDoctors_HappyPath() {
        Long doctorId = 1L;
        DoctorProfileDO doctor = DoctorProfileDO.builder().id(doctorId).build();
        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(repository.findByDoctor_IdAndDate(anyLong(), any())).thenReturn(Collections.emptyList());
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        List<DoctorScheduleDO> slots = service.generateNext5DaysSlotsForAllDoctors(List.of(doctorId));

        assertThat(slots).isNotEmpty();
        verify(repository, atLeastOnce()).save(any());
        verify(doctorRepository).findById(doctorId);
    }

    @Test
    void generateNext5DaysSlotsForAllDoctors_Erro() {
        Long doctorId = 1L;
        when(doctorRepository.findById(doctorId)).thenReturn(Optional.empty());

        try {
            service.generateNext5DaysSlotsForAllDoctors(List.of(doctorId));
        } catch (RuntimeException e) {
            assertThat(e.getMessage()).isEqualTo("Doctor not found");
        }

        verify(doctorRepository).findById(doctorId);
    }

    @Test
    void getSlotById_HappyPath() {
        DoctorScheduleDO slot = DoctorScheduleDO.builder().id(1L).build();
        when(repository.findById(1L)).thenReturn(Optional.of(slot));

        Optional<DoctorScheduleDO> result = service.getSlotById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(1L);
        verify(repository).findById(1L);
    }

    @Test
    void getSlotById_Erro() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        Optional<DoctorScheduleDO> result = service.getSlotById(1L);

        assertThat(result).isEmpty();
        verify(repository).findById(1L);
    }

    @Test
    void getAvailableSlots_HappyPath() {
        LocalDate date = LocalDate.now();
        DoctorScheduleDO slot = DoctorScheduleDO.builder().booked(false).build();
        when(repository.findByDoctor_IdAndDateAndBookedFalse(1L, date)).thenReturn(List.of(slot));

        List<DoctorScheduleDO> result = service.getAvailableSlots(1L, date);

        assertThat(result).hasSize(1);
        verify(repository).findByDoctor_IdAndDateAndBookedFalse(1L, date);
    }

    @Test
    void getTakenTimes_HappyPath() {
        LocalDate date = LocalDate.now();
        DoctorScheduleDO bookedSlot = DoctorScheduleDO.builder().booked(true).startTime(LocalTime.of(10, 0)).build();
        DoctorScheduleDO freeSlot = DoctorScheduleDO.builder().booked(false).startTime(LocalTime.of(10, 30)).build();
        when(repository.findByDoctor_IdAndDate(1L, date)).thenReturn(List.of(bookedSlot, freeSlot));
        List<LocalTime> takenTimes = service.getTakenTimes(1L, date);
        assertThat(takenTimes).containsExactly(LocalTime.of(10, 0));
        verify(repository).findByDoctor_IdAndDate(1L, date);
    }

    @Test
    void getScheduleByDoctor_HappyPath() {
        LocalDate today = LocalDate.now();
        DoctorScheduleDO slot = DoctorScheduleDO.builder().date(today.plusDays(1)).build();
        when(repository.findByDoctor_IdAndDateAfter(1L, today)).thenReturn(List.of(slot));
        List<DoctorScheduleDO> schedule = service.getScheduleByDoctor(1L);
        assertThat(schedule).hasSize(1);
        verify(repository).findByDoctor_IdAndDateAfter(1L, today);
    }

    @Test
    void getScheduleByDoctorAndStartTime_HappyPath() {
        LocalTime time = LocalTime.of(9, 0);
        DoctorScheduleDO slot = DoctorScheduleDO.builder().id(1L).startTime(time).build();
        when(repository.findByDoctor_IdAndStartTime(1L, time)).thenReturn(Optional.of(slot));
        Optional<DoctorScheduleDO> result = service.getScheduleByDoctorAndStartTime(1L, time);
        assertThat(result).isPresent();
        assertThat(result.get().getStartTime()).isEqualTo(time);
        verify(repository).findByDoctor_IdAndStartTime(1L, time);
    }

    @Test
    void saveSchedule_HappyPath() {
        DoctorScheduleDO slot = DoctorScheduleDO.builder().id(1L).build();
        when(repository.save(slot)).thenReturn(slot);
        DoctorScheduleDO result = service.saveSchedule(slot);
        assertThat(result.getId()).isEqualTo(1L);
        verify(repository).save(slot);
    }
}