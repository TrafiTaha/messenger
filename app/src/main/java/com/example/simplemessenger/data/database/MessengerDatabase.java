package com.example.simplemessenger.data.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.simplemessenger.data.model.User;
import com.example.simplemessenger.data.model.Message;
import com.example.simplemessenger.data.model.Conversation;

@Database(entities = {User.class, Message.class, Conversation.class}, version = 1, exportSchema = false)
public abstract class MessengerDatabase extends RoomDatabase {

    private static MessengerDatabase instance;

    public static synchronized MessengerDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    MessengerDatabase.class, "messenger_database")
                    .build();
        }
        return instance;
    }
}
