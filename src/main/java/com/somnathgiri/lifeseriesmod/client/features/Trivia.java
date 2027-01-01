package com.somnathgiri.lifeseriesmod.client.features;

import com.somnathgiri.lifeseriesmod.LifeSeries;
import com.somnathgiri.lifeseriesmod.client.gui.trivia.ConfirmQuizAnswerScreen;
import com.somnathgiri.lifeseriesmod.client.gui.trivia.NewQuizScreen;
import com.somnathgiri.lifeseriesmod.client.gui.trivia.QuizScreen;
import com.somnathgiri.lifeseriesmod.client.network.LifeSeriesNetworkHandlerClient;
import com.somnathgiri.lifeseriesmod.network.packets.TriviaQuestionPayload;
import com.somnathgiri.lifeseriesmod.seasons.season.Seasons;
import com.somnathgiri.lifeseriesmod.utils.enums.TriviaGuiType;
import com.somnathgiri.lifeseriesmod.utils.versions.VersionControl;
import net.mat0u5.matlib.client.render.RenderUtils;
import net.mat0u5.matlib.utils.other.TextUtils;

import java.util.ArrayList;
import java.util.List;

public class Trivia {
    public static String question = "";
    public static List<String> answers = new ArrayList<>();
    public static int difficulty = 0;
    public static int secondsToComplete = 0;
    public static long timestamp = 0;
    public static int ticksPassed = 0;
    public static TriviaGuiType triviaGuiType = null;
    public static void receiveTrivia(TriviaQuestionPayload payload) {
        question = payload.question();
        answers = payload.answers();
        difficulty = payload.difficulty();
        timestamp = payload.timestamp();
        secondsToComplete = payload.timeToComplete();
        if (VersionControl.isDevVersion()) LifeSeries.LOGGER.info(TextUtils.formatString("[PACKET_CLIENT] Received trivia question: {{}, {}, {}}", question, difficulty, answers));
        openGui();
    }

    public static void updateTicksPassed(int ticksPassed) {
        Trivia.ticksPassed = ticksPassed;
    }

    public static int getRemainingTicks() {
        return (secondsToComplete*20) - ticksPassed;
    }

    public static int getRemainingSeconds() {
        return getRemainingTicks() / 20;
    }

    public static boolean isDoingTrivia() {
        if (Trivia.secondsToComplete == 0) return false;
        int remaining = Trivia.getRemainingSeconds();
        if (remaining <= 0) return false;
        if (remaining > 1000000) return false;
        return true;
    }

    public static void openGui() {
        if (LifeSeries.modDisabled()) return;
        if (question.isEmpty() || answers.isEmpty()) return;
        boolean newScreen = (triviaGuiType == null && LifeSeries.isSeason(Seasons.NICE_LIFE)) || triviaGuiType == TriviaGuiType.NICE_LIFE;
        if (newScreen) {
            RenderUtils.setScreen(new NewQuizScreen());
        }
        else {
            RenderUtils.setScreen(new QuizScreen());
        }
    }

    public static void closeGui() {
        if (RenderUtils.getScreen() == null) return;
        if (RenderUtils.getScreen() instanceof QuizScreen || RenderUtils.getScreen() instanceof ConfirmQuizAnswerScreen) {
            RenderUtils.getScreen().onClose();
        }
    }

    public static void resetTrivia() {
        question = "";
        answers = new ArrayList<>();
        difficulty = 0;
        secondsToComplete = 0;
        timestamp = 0;
        ticksPassed = 0;
        closeGui();
    }

    public static void sendAnswer(int answer) {
        resetTrivia();
        LifeSeriesNetworkHandlerClient.sendTriviaAnswer(answer);
    }
}
