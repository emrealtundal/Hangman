import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.IOException;
import java.util.Random;
import java.util.Scanner;

public class Main {
    static Random random = new Random();
    static Scanner sc = new Scanner(System.in);
    public static void main(String[] args) throws IOException {
        Queue QName = new Queue(2500); // Queue names
        Queue QScore = new Queue(2500); // Queue scores
        Stack AnimalStack = new Stack(2500); //Animal stack
        Stack LetterStack = new Stack(2500);
        Stack WordStack = new Stack(2500);
        Stack BoardStack = new Stack(2500);
        Stack MissingLetterStack = new Stack(2500);
        Score totalScore;
        //*************************************************************************************************//

        String selectedWord;
        boolean isLost;
        boolean playAgain;
        int jokerCount;

        //----------------------------------- Creating highscore queues------------------------------------//

        String filePath = "highscoretable.txt";

        // Create a FileReader object to read the file
        FileReader fileReader1 = new FileReader(filePath);

        // Create a BufferedReader object to read lines efficiently
        BufferedReader bufferedReader1 = new BufferedReader(fileReader1);

        // Read each line from the file until reaching the end
        String line;
        while ((line = bufferedReader1.readLine()) != null) {
            // Split each line into name and score
            String[] parts = line.split(" ");
            for (int i = 0; i < parts.length/2; i++) {
                String name = parts[2*i];
                int score = Integer.parseInt(parts[(2*i+1)]);

                // Add name to QName queue
                QName.Enqueue(name);

                // Add score to QScore queue
                QScore.Enqueue(score);
            }
        }
        bufferedReader1.close();

        //----------------------------------- Creating animals stack------------------------------------//

        filePath = "animals.txt";

        // Create a FileReader object to read the file
        FileReader fileReader2 = new FileReader(filePath);

        // Create a BufferedReader object to read lines efficiently
        BufferedReader bufferedReader2 = new BufferedReader(fileReader2);

        // Read each line from the file until reaching the end
        while ((line = bufferedReader2.readLine()) != null) {
            // Add animal name to AnimalStack
            AnimalStack.Push(line);
        }


        //---------------------------------- BEGINNING OF THE GAME ----------------------------------//

        sortAndPrintQueues(QName,QScore);
        printScoreboardToTextFile(QName,QScore);
        while (true){
            System.out.println("\n\n");
            totalScore= new Score(120);
            resetStack(BoardStack);
            resetStack(LetterStack);
            resetStack(MissingLetterStack);
            jokerCount = 1;
            for (int i = 0; i < 26; i++) {
                char c = (char)(i+65);
                LetterStack.Push(c);
            }
            selectedWord = selectWord(AnimalStack,WordStack);
            generateWordStack(selectedWord,WordStack);
            generateBoardStack(BoardStack,WordStack);
            printBoardStack(BoardStack,WordStack);
            System.out.print("     Misses : ");
            printLetterStack(MissingLetterStack);
            System.out.print("       Score : "+totalScore.getTotalScore()+"    ");
            printLetterStack(LetterStack);
            while(true){
                if(totalScore.getTotalScore() <= 0){ // Kaybetme koşulu
                    isLost = true;
                    break;
                }
                if(isGuessed(BoardStack)){ // Kazanma koşulu
                    isLost = false;
                    break;
                }
                boolean flag = false;
                while (true){
                    System.out.print("\nGuess : ");
                    String guess = sc.nextLine();
                    if(guess.equalsIgnoreCase("joker")){
                        if(jokerCount > 0){
                            System.out.println("Joker is using...");
                            useJoker(BoardStack,WordStack,LetterStack,MissingLetterStack,totalScore);
                            jokerCount--;
                            flag = true;
                        }
                        else{
                            System.out.println("You've already used joker!");
                            flag = false;
                        }

                    } else if (guess.length() != 1 || !Character.isLetter(guess.charAt(0))) {
                        System.out.println("Please enter a letter!");
                        flag = false;

                    } else if (isTurkishLetter(guess.charAt(0))) {
                        System.out.println("Please enter a letter from English alphabet!");
                        flag = false;

                    } else{
                        char letterGuess = guess.charAt(0);
                        openLetters(letterGuess,BoardStack,LetterStack,MissingLetterStack,WordStack,totalScore);
                        flag = true;
                    }
                    if(flag)break;
                }
            }
            if(isLost){
                System.out.println("\n\nYou lost !!\nYour score is "+totalScore.getTotalScore());
            }
            else {
                System.out.println("\n\nYou win !!\nYour score is "+totalScore.getTotalScore());
                System.out.print("What is your name : ");
                String name = sc.next();
                QName.Enqueue(name);
                QScore.Enqueue(totalScore.getTotalScore());
            }
            sortAndPrintQueues(QName,QScore);
            printScoreboardToTextFile(QName,QScore);
            System.out.println("\nPlay again?");
            while(true){
                String playAgainAnswer = sc.nextLine();
                if(playAgainAnswer.equalsIgnoreCase("y")){
                    playAgain = true;
                    break;
                } else if (playAgainAnswer.equalsIgnoreCase("n")) {
                    playAgain = false;
                    break;
                }else{
                    System.out.println("Please press Y or N");
                }
            }
            if(!playAgain){
                break;
            }
        }
    }

    public static void printScoreboard(Queue QName, Queue QScore){
        int number_of_players = QName.Size();
        for (int i = 0; i < number_of_players; i++) {
            if(i<12){
                System.out.print("\n"+QName.Peek()+" "+QScore.Peek());
            }
            QName.Enqueue(QName.Dequeue());
            QScore.Enqueue(QScore.Dequeue());
        }
    }

    public static void sortAndPrintQueues(Queue QName, Queue QScore){
        int number_of_players = QName.Size();
        int maxScore = 0;
        String maxName = "";
        Queue sortedQName = new Queue(1500);
        Queue sortedQScore = new Queue(1500);

        for (int i = 0; i < number_of_players; i++) {
            maxScore=0;

            for (int j = 0; j < QName.Size(); j++) { // maxScore ve skor sahibi maxName bulunuyor
                if (((int) QScore.Peek() >= maxScore)) {
                    maxScore = (int) QScore.Peek();
                    maxName = QName.Peek().toString();
                }
                QName.Enqueue(QName.Dequeue());
                QScore.Enqueue(QScore.Dequeue());
            }
            for (int j = 0; j < QName.Size(); j++) { // Queue tekrar oluşturuluyor ama en iyi skorlu oyuncu queue'dan çıkarılıyor
                if(QName.Peek().toString().equals(maxName)){
                    QName.Dequeue();
                    QScore.Dequeue();
                }else {
                    QName.Enqueue(QName.Dequeue());
                    QScore.Enqueue(QScore.Dequeue());
                }
            }
            sortedQScore.Enqueue(maxScore);
            sortedQName.Enqueue(maxName);
        }
        while(!QName.isEmpty()){
            QName.Dequeue();
            QScore.Dequeue();
        }
        while(!sortedQName.isEmpty()){
            QName.Enqueue(sortedQName.Dequeue());
            QScore.Enqueue(sortedQScore.Dequeue());
        }
        printScoreboard(QName,QScore);
    }

    public static String selectWord(Stack AnimalsStack,Stack WordStack){
        Stack temp = new Stack(100);
        int order = random.nextInt(AnimalsStack.Size());
        int number_of_animals = AnimalsStack.Size();
        String selectedWord = "";
        if (order == 0) {
            selectedWord = AnimalsStack.Pop().toString();
        }
        else{
            for (int i = 0; i < order; i++) {
                temp.Push(AnimalsStack.Pop());
            }
            selectedWord = AnimalsStack.Pop().toString();
            int number_of_temp = temp.Size();
            for (int i = 0; i < number_of_temp; i++) {
                AnimalsStack.Push(temp.Pop());
            }
        }
        return selectedWord;
    }

    public static void generateBoardStack(Stack BoardStack, Stack WordStack){
        int length_of_word = WordStack.Size();

        for (int i = 0; i < length_of_word; i++) {
            BoardStack.Push('-');
        }
    }

    public static void changeBoardStack(int index,Stack BoardStack,char letterGuess){
        int length_of_stack = BoardStack.Size();
        Stack temp = new Stack(1000);
        for (int i = 0; i < length_of_stack; i++) {
            if(i == index){
                BoardStack.Pop();
                temp.Push(letterGuess);
            }else {
                temp.Push(BoardStack.Pop());
            }
        }
        for (int i = 0; i < length_of_stack; i++) {
            BoardStack.Push(temp.Pop());
        }
    }

    public static void printBoardStack(Stack BoardStack,Stack WordStack){
        int length_of_word = WordStack.Size();
        Stack temp = new Stack(1000);

        for (int i = 0; i < length_of_word; i++) {
            temp.Push(BoardStack.Pop());
        }
        for (int i = 0; i < length_of_word; i++) {
            if((char)temp.Peek() == 'i'){
                System.out.print("I "); // to prevent print capital İ
            }else{
                System.out.print(temp.Peek().toString().toUpperCase()+" ");
            }
            BoardStack.Push(temp.Pop());

        }
    }

    public static void useJoker(Stack BoardStack,Stack WordStack,Stack LetterStack,Stack MissingLetterStack,Score totalScore){
        Stack temp = new Stack(200);
        boolean letterToOpenFound = false;
        int length_of_word = BoardStack.Size();
        char letterToOpen = ' ';
        while(true){
            int index = random.nextInt(length_of_word);
            int i=0;
            while (!WordStack.isEmpty()){
                if(i == index){
                    if(!isEnteredBefore((char)WordStack.Peek(),LetterStack)){
                        letterToOpen = (char)WordStack.Peek();
                        letterToOpenFound = true;
                    }
                }
                temp.Push(WordStack.Pop());
                i++;
            }
            while (!temp.isEmpty()){
                WordStack.Push(temp.Pop());
            }
            if(letterToOpenFound){
                openLetters(letterToOpen,BoardStack,LetterStack,MissingLetterStack,WordStack,totalScore);
                break;
            }
        }


    }

    public static void openLetters(char letterGuess, Stack BoardStack, Stack LetterStack,Stack MissingLetterStack, Stack WordStack,Score totalScore){
        Stack temp = new Stack(100);
        int number_of_letters_stack = WordStack.Size();

        for (int i = 0; i < number_of_letters_stack; i++) {
            char checkingLetter = (char)WordStack.Peek();
            temp.Push(WordStack.Pop());
            if(String.valueOf(letterGuess).equalsIgnoreCase(String.valueOf(checkingLetter))){
                changeBoardStack(i ,BoardStack, letterGuess);
            }
        }
        for (int i = 0; i < number_of_letters_stack; i++) {
            WordStack.Push(temp.Pop());
        }
        if(isEnteredBefore(letterGuess,LetterStack)){
            System.out.println("You entered the same letter before.");
        }
        else if(!contains(letterGuess,BoardStack,WordStack)){

            if (isVowel(letterGuess)) {
                totalScore.setTotalScore(totalScore.getTotalScore() - 15);
            } else {
                totalScore.setTotalScore(totalScore.getTotalScore() - 20);
            }
            removeFromLetterStack(letterGuess,LetterStack,MissingLetterStack,false);
            printBoardStack(BoardStack,WordStack);
            System.out.print("     Misses : ");
            printLetterStack(MissingLetterStack);
            System.out.print("       Score : "+totalScore.getTotalScore()+"    ");
            printLetterStack(LetterStack);



        }
        else{
            removeFromLetterStack(letterGuess,LetterStack,MissingLetterStack,true);
            printBoardStack(BoardStack,WordStack);
            System.out.print("     Misses : ");
            printLetterStack(MissingLetterStack);
            System.out.print("       Score : "+totalScore.getTotalScore()+"    ");
            printLetterStack(LetterStack);
        }


    }

    public static boolean contains(char letter,Stack BoardStack,Stack WordStack){
        Stack temp = new Stack(100);
        boolean contains = false;
        int number_of_letters_stack = WordStack.Size();

        for (int i = 0; i < number_of_letters_stack; i++) {
            char checkingLetter = (char)WordStack.Peek();
            temp.Push(WordStack.Pop());
            if(String.valueOf(letter).equalsIgnoreCase(String.valueOf(checkingLetter))){
                contains = true;
                changeBoardStack(i ,BoardStack, letter);
            }
        }
        for (int i = 0; i < number_of_letters_stack; i++) {
            WordStack.Push(temp.Pop());
        }
        return contains;
    }

    public static void generateWordStack(String selectedWord,Stack WordStack){
        int wordLength = selectedWord.length();

        while(!WordStack.isEmpty()){
            WordStack.Pop();
        }
        for (int i = 0; i < wordLength; i++) {
            WordStack.Push(selectedWord.charAt(i));
        }
    }

    public static void removeFromLetterStack(char letter,Stack LetterStack, Stack MissingLetterStack,boolean isCorrect ){
        Stack temp = new Stack(150);
        if (!isCorrect) {
            while(!LetterStack.isEmpty()){
                if(String.valueOf(letter).equalsIgnoreCase(String.valueOf(LetterStack.Peek()))){
                    MissingLetterStack.Push(LetterStack.Pop());
                }
                else{
                    temp.Push(LetterStack.Pop());
                }
            }
            while(!temp.isEmpty()){
                LetterStack.Push(temp.Pop());
            }
        }else{
            while(!LetterStack.isEmpty()){
                if(String.valueOf(letter).equalsIgnoreCase(String.valueOf(LetterStack.Peek()))){
                    LetterStack.Pop();
                }
                else{
                    temp.Push(LetterStack.Pop());
                }
            }
            while(!temp.isEmpty()){
                LetterStack.Push(temp.Pop());
            }
        }

    }

    public static void printLetterStack(Stack LetterStack){
        Stack temp = new Stack(150);

        while (!LetterStack.isEmpty()){
            temp.Push(LetterStack.Pop());
        }
        while(!temp.isEmpty()){
            System.out.print(temp.Peek().toString().toUpperCase()+" ");
            LetterStack.Push(temp.Pop());
        }

    }

    public static void resetStack(Stack stack){
        while(!stack.isEmpty()){
            stack.Pop();
        }
    }

    public static void printScoreboardToTextFile(Queue QName,Queue QScore) throws IOException{
        String filePath = "highscoretable.txt";
        BufferedWriter writer = new BufferedWriter(new FileWriter(filePath));

        int length_of_queue = QName.Size();

        // Write to the file
        for (int i = 0; i < length_of_queue; i++) {
            if(i == 0){
                writer.write(QName.Peek().toString()+" "+QScore.Peek());
            }
            else if(i<12){
                writer.write("\n"+QName.Peek().toString()+" "+QScore.Peek());
            }
            QName.Enqueue(QName.Dequeue());
            QScore.Enqueue(QScore.Dequeue());
        }
        // Close the writer
        writer.close();
    }

    public static boolean isEnteredBefore(char letterGuess, Stack LetterStack){
        Stack temp = new Stack(150);
        boolean isEnteredBefore = true;
        while(!LetterStack.isEmpty()){
            if(String.valueOf(letterGuess).equalsIgnoreCase(String.valueOf(LetterStack.Peek()))){
                isEnteredBefore = false;
            }
            temp.Push(LetterStack.Pop());
        }
        while (!temp.isEmpty()){
            LetterStack.Push(temp.Pop());
        }
        return isEnteredBefore;
    }

    public static boolean isGuessed(Stack BoardStack){
        Stack temp = new Stack(200);
        boolean isGuessed = true;
        while (!BoardStack.isEmpty()){
            if((char)BoardStack.Peek() == '-'){
                isGuessed = false;
            }
            temp.Push(BoardStack.Pop());
        }
        while(!temp.isEmpty()){
            BoardStack.Push(temp.Pop());
        }
        return isGuessed;
    }

    public static boolean isVowel(char letter){
        return letter == 'a' || letter == 'e' || letter == 'i' || letter == 'o' || letter == 'u' ||
                letter == 'A' || letter == 'E' || letter == 'I' || letter == 'O' || letter == 'U';
    }

    public static boolean isTurkishLetter(char letter){
        return  letter == 'ç' || letter == 'ğ' || letter == 'ı' || letter == 'ö' || letter == 'ş' || letter == 'ü' ||
                letter == 'Ç' || letter == 'Ğ' || letter == 'İ' || letter == 'Ö' || letter == 'Ş' || letter == 'Ü';
    }

}
