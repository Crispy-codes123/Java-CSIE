package eu.deic.db;

import com.mongodb.client.*;
import org.bson.Document;

import java.beans.IntrospectionException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.concurrent.*;

public class MainProgNoSql {
    public static void main(String[] args) {

        MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017");
        MongoDatabase mongoDatabase = mongoClient.getDatabase("testDB");
        MongoCollection<Document> objTableAkaCollection = mongoDatabase.getCollection("usersCollection");



        Document EOFDoc = new Document("EOF", true);

        BlockingQueue<Document> queue = new LinkedBlockingQueue<>();

        ExecutorService executor = Executors.newFixedThreadPool(2);
        executor.submit(()->{
           //read from file
            try(BufferedReader br=new BufferedReader(new FileReader("./data.csv"))){
                br.readLine();
                String line="";
                while((line=br.readLine())!=null){
                    String[] objTokens = line.split(",");
                    Document objDocAsJson=new Document();
                    objDocAsJson.append("id", Integer.parseInt(objTokens[0]));
                    objDocAsJson.append("name", objTokens[1]);
                    objDocAsJson.append("email", objTokens[2]);
                    objDocAsJson.append("age", Integer.parseInt(objTokens[3]));

                    queue.put(objDocAsJson);
                    System.out.println("file (HDD) -> queue (RAM): "+objDocAsJson.toJson());
                }
                queue.put(EOFDoc);
            }catch (Exception e){
                e.printStackTrace();
            }
        });
        executor.submit(()->{
            //write: insert into mongo db8+
            try{
                while(true) {
                    Document doc = queue.take();
                    if(doc.toJson().equals(EOFDoc.toJson())) {
                        break;
                    }
                    System.out.println("queue (RAM)-> NoSQL_DB: "+doc.toJson());
                    objTableAkaCollection.insertOne(doc);
                }
            }catch (Exception e){
                e.printStackTrace();
            }


        });
        executor.shutdown();
        try{
            executor.awaitTermination(2, TimeUnit.MINUTES);
            System.out.println("Done!");
        }catch(InterruptedException e){
            throw new RuntimeException(e);
        }

        System.out.println("main thread after exec 2 threads");
        FindIterable<Document> objFindIterable = objTableAkaCollection.find();
        for(Document doc: objFindIterable){
            System.out.println(doc.toJson());
        }
        mongoClient.close();

    }
}
