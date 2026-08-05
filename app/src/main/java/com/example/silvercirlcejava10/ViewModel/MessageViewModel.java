package com.example.silvercirlcejava10.ViewModel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.silvercirlcejava10.Data.FirebaseRepository;
import com.google.firebase.database.DataSnapshot;

public class MessageViewModel extends ViewModel {

    private final FirebaseRepository repository;
    private final MutableLiveData<String> message;

    public MessageViewModel() {
        repository = new FirebaseRepository();
        message = new MutableLiveData<>();
    }

    public LiveData<String> getMessage() {
        return message;
    }

    public void writeMessage(String msg) {
        repository.writeMessage("messages", msg);
    }

    public void listenForUpdates() {
        repository.listenToRealtimeUpdates("messages", new FirebaseRepository.OnDataReceived() {
            @Override
            public void onDataReceived(DataSnapshot snapshot) {
                message.postValue(snapshot.getValue(String.class));
            }
        });
    }
}
