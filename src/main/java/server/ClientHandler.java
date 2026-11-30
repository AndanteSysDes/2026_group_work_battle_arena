package server;

import client.Protocol;
import game.BattleResult;
import game.BattleResultConverter;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private static final String SEPARATOR = "#";
    private final Socket socket;
    private FileIO fileIo;

    public ClientHandler(Socket socket, FileIO fileIo) {
        this.socket = socket;
        this.fileIo = fileIo;
    }

    @Override
    public void run() {

        try(Socket client = socket){
            BufferedReader in = new BufferedReader
                    (new InputStreamReader
                            (client.getInputStream()));
            PrintWriter out = new PrintWriter
                    (client.getOutputStream(), true);

            String message;

            while((message = in.readLine()) != null) {

                String[] parts = message.split(SEPARATOR,2);
                String command = parts[0].trim();
                String data = parts.length > 1 ? parts[1] : "";

                if(command.equals(Protocol.SAVE.toString())){
                    System.out.println(client.getRemoteSocketAddress() + " SAVE request : " + data);
                    String result = save(data);
                    out.println(result);
                    return;
                }
                if(command.equals(Protocol.LOAD.toString())){
                    System.out.println(client.getRemoteSocketAddress() + " LOAD request" );
                    String loadData = load();
                    out.println(loadData);
                    return;
                }

                out.println("Invalid request");
                return;
            }

        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }

    private String save(String latestData){
        try{
            BattleResult saveData = BattleResultConverter.parse(latestData);
            String result = fileIo.save(saveData);

            return result;

        } catch (IllegalArgumentException e) {
            return "The data you sent has invalid data structure: " + e.getMessage();
        } catch (IOException e) {
            System.out.println("An error occurred during file saving: " + e.getMessage());
            return "An error occurred during file saving.";
        }
    }

    private String load(){
        try{
            String loadData = fileIo.load();
            return loadData;
        } catch (IOException e) {
            System.out.println("An error occurred during file loading: " + e.getMessage());
            return "An error occurred during file loading.";
        }
    }
}
