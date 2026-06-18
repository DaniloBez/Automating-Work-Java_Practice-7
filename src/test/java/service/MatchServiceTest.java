package service;

import entity.Match;
import entity.MatchStatus;
import entity.User;
import entity.UserRole;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import repository.MatchRepository;
import repository.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MatchServiceTest {
    @Mock
    private MatchRepository matchRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private MatchService matchService;

    @Test
    @DisplayName("Base Mockito 1 & SoftAssertions")
    void shouldUpdateScoreAndSetWinner() {
        when(matchRepository.findById(1L)).thenReturn(
                Optional.of(new Match(
                        1L,
                        1,
                        2
                ))
        );
        when(userRepository.findById(1)).thenReturn(
                Optional.of(new User(
                        1,
                        "player1",
                        "password1"
                ))
        );
        when(userRepository.findById(2)).thenReturn(
                Optional.of(new User(
                        2,
                        "player2",
                        "password2"
                ))
        );

        Match match = matchService.finishMatch(1L, 1, 2);

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(match.getUser1Score()).isEqualTo(1);
        softly.assertThat(match.getUser2Score()).isEqualTo(2);
        softly.assertThat(match.getWinnerId()).isEqualTo(2);
        softly.assertThat(match.getStatus()).isEqualTo(MatchStatus.COMPLETED);
        softly.assertThat(match.getFinishedAt()).isNotNull();

        softly.assertAll();
    }

    @Test
    @DisplayName("Base Mockito 2 & Never")
    void shouldThrowExceptionMatchNotFound() {
        when(matchRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchService.finishMatch(1L, 1, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Match not found");

        verify(userRepository, never()).save(any());
        verify(matchRepository, never()).save(any());
        verify(notificationService, times(0)).sendMatchResult(anyInt(), anyLong(), anyString());
    }

    @Test
    @DisplayName("Base Mockito 3")
    void shouldThrowExceptionMatchAlreadyFinished() {
        Match match = new Match(1L, 1, 2);
        match.setStatus(MatchStatus.COMPLETED);
        when(matchRepository.findById(1L)).thenReturn(Optional.of(match));

        assertThatThrownBy(() -> matchService.finishMatch(1L, 1, 1))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Match is already finished");
    }

    @Test
    @DisplayName("Verify & Times")
    void shouldCallSaveAndSendNotifications() {
        when(matchRepository.findById(1L)).thenReturn(
                Optional.of(new Match(
                        1L,
                        1,
                        2
                ))
        );
        when(userRepository.findById(1)).thenReturn(
                Optional.of(new User(
                        1,
                        "player1",
                        "password1"
                ))
        );
        when(userRepository.findById(2)).thenReturn(
                Optional.of(new User(
                        2,
                        "player2",
                        "password2"
                ))
        );

        matchService.finishMatch(1L, 1, 2);

        verify(userRepository, times(2)).save(any());
        verify(matchRepository, times(1)).save(any());

        verify(notificationService, times(1))
                .sendMatchResult(1, 1L, "You lost!");

        verify(notificationService, times(1))
                .sendMatchResult(2, 1L, "You won!");
    }

    @Test
    @DisplayName("AssertJ List")
    void shouldReturnFilteredAndExtractedList() {
        Match m1 = new Match(1L, 1, 2);
        m1.setStatus(MatchStatus.COMPLETED);
        Match m2 = new Match(1L, 1, 2);
        m2.setStatus(MatchStatus.COMPLETED);
        Match m3 = new Match(1L, 1, 3);

        when(matchRepository.findByUserId(1))
                .thenReturn(List.of(m1, m2, m3));

        List<Match> matches = matchService.getUserMatches(1);

        assertThat(matches)
                .hasSize(3)
                .filteredOn(match -> match.getStatus() == MatchStatus.COMPLETED).hasSize(2)
                .extracting("user1Id").containsOnly(1);
    }

    @Test
    @DisplayName("PIT Survived")
    void shouldAdd30PointsWhenWinnerEloLessThan1000() {
        User winner = new User(
                1,
                "player1",
                "password1",
                UserRole.PLAYER,
                0,
                500,
                false,
                null
        );
        User loser = new User(
                2,
                "player2",
                "password2",
                UserRole.PLAYER,
                0,
                1200,
                false,
                null
        );

        when(matchRepository.findById(1L))
                .thenReturn(Optional.of(new Match(1L, 1, 2)));

        when(userRepository.findById(1))
                .thenReturn(Optional.of(winner));

        when(userRepository.findById(2))
                .thenReturn(Optional.of(loser));

        matchService.finishMatch(1L, 2, 1);

        assertEquals(530, winner.getEloRating());
    }

    @Test
    @DisplayName("PIT Killed")
    void shouldAdd15PointsWhenWinnerEloExactly1000() {
        User winner = new User(
                1,
                "player1",
                "password1",
                UserRole.PLAYER,
                0,
                1000,
                false,
                null
        );
        User loser = new User(
                2,
                "player2",
                "password2",
                UserRole.PLAYER,
                0,
                1200,
                false,
                null
        );

        when(matchRepository.findById(1L))
                .thenReturn(Optional.of(new Match(1L, 1, 2)));

        when(userRepository.findById(1))
                .thenReturn(Optional.of(winner));

        when(userRepository.findById(2))
                .thenReturn(Optional.of(loser));

        matchService.finishMatch(1L, 2, 1);

        assertEquals(1015, winner.getEloRating());
    }
}
