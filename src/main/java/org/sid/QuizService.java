package org.sid;
import io.grpc.stub.StreamObserver;
import quizgame.QuizOuterClass;
import quizgame.QuizOuterClass.*;
import quizgame.QuizGameGrpc;

import java.util.ArrayList;
import java.util.List;


public class QuizService extends QuizGameGrpc.QuizGameImplBase{
    public ArrayList<QuizOuterClass.Quiz>quizes=new ArrayList<>();
    public ArrayList<QuizOuterClass.Player>players=new ArrayList<>();
    public ArrayList<PlayRequest>plays=new ArrayList<>();

    public QuizService() {
        // Sample quizzes
        quizes.add(Quiz.newBuilder()
                .setId(1)
                .setQuestion("What is 2 + 2?")
                .setAnswer1("1")
                .setAnswer2("2")
                .setAnswer3("3")
                .setAnswer4("4")
                .setCorrectAnswer(4)
                .build());
        quizes.add(Quiz.newBuilder()
                .setId(2)
                .setQuestion("Capital of France?")
                .setAnswer1("Paris")
                .setAnswer2("London")
                .setAnswer3("Berlin")
                .setAnswer4("Rome")
                .setCorrectAnswer(1)
                .build());

        // Sample players
        players.add(Player.newBuilder()
                .setPlayerName("Alice")
                .setScore(0)
                .build());
    }

    @Override
    public void getAllQuizzes(quizgame.QuizOuterClass.Empty request, StreamObserver<QuizOuterClass.QuizList> responseObserver) {
    QuizOuterClass.QuizList.Builder response=QuizOuterClass.QuizList.newBuilder();
    response.addAllQuizzes(quizes);
    responseObserver.onNext(response.build());
    responseObserver.onCompleted();
    }

    @Override
    public void getAllPlayers(Empty request, StreamObserver<PlayerList> responseObserver) {
        QuizOuterClass.PlayerList.Builder response=QuizOuterClass.PlayerList.newBuilder();
        response.addAllPlayers(players);
        responseObserver.onNext(response.build());
        responseObserver.onCompleted();
    }

    @Override
        public void getQuestion(GetQuestionRequest request, StreamObserver<Quiz> responseObserver) {
        QuizOuterClass.Quiz.Builder response=QuizOuterClass.Quiz.newBuilder();

        for (QuizOuterClass.Quiz q:quizes){
            if(q.getId()==request.getId()){
                responseObserver.onNext(q);
                responseObserver.onCompleted();
                break;
            }
        }

    }

    @Override
    public void registerPlayer(RegisterPlayerRequest request, StreamObserver<Empty> responseObserver) {
        QuizOuterClass.Empty.Builder response=QuizOuterClass.Empty.newBuilder();
        String playerName=request.getPlayerName();
        QuizOuterClass.Player newPlayer=Player.newBuilder().setPlayerName(playerName).setScore(0).build();
        players.add(newPlayer);
        responseObserver.onNext(Empty.newBuilder().build());
        responseObserver.onCompleted();
    }

    @Override
    public void play(PlayRequest request, StreamObserver<Empty> responseObserver) {
        QuizOuterClass.Empty.Builder response = QuizOuterClass.Empty.newBuilder();
        int quizId=(int)request.getQuizId();
        String playerName=request.getPlayerName();
        int selectedAnswer=(int)request.getSelectedAnswer();
        QuizOuterClass.GetQuestionRequest getQuestReq= GetQuestionRequest.newBuilder().setId(quizId).build();
        QuizOuterClass.Quiz quiz=QuizOuterClass.Quiz.newBuilder().build();
        getQuestion(getQuestReq, new StreamObserver<Quiz>() {
            @Override
            public void onNext(Quiz quiz) {
                System.out.println("Quiz received: " + quiz.getQuestion());
                if(quiz.getCorrectAnswer()==selectedAnswer){
                    for(int i=0;i<players.size();i++){
                        Player p=players.get(i);
                        if(p.getPlayerName().equals(playerName)){
                            Player updatedPlayer=Player.newBuilder(p).setScore(p.getScore()+1).build();
                            players.set(i,updatedPlayer);
                            break;
                        }
                    }
                }
            }

            @Override
            public void onError(Throwable throwable) {
                System.err.println("Error: " + throwable.getMessage());
            }

            @Override
            public void onCompleted() {
                System.out.println("getQuestion RPC completed");
            }
        });
        plays.add(request);
        responseObserver.onNext(Empty.newBuilder().build());
        responseObserver.onCompleted();
    }

    @Override
    public void getPlayerScores(Empty request, StreamObserver<PlayList> responseObserver) {
        PlayList.Builder response = PlayList.newBuilder();
        response.addAllPlays(plays);
        responseObserver.onNext(response.build());
        responseObserver.onCompleted();
    }
}