package com.example.myapplication.ui.chatbot;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;

public class ChatBotFragment extends Fragment {

    private RecyclerView recyclerViewChat;
    private EditText editTextMessage;
    private ImageButton buttonSend;
    private ChatAdapter chatAdapter;
    private List<Message> messageList;
    private Chip chipHolland, chipIndustry, chipInfo;
    private ChatBotViewModel viewModel;
    private int loadingMessageIndex = -1;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_chatbot, container, false);


        recyclerViewChat = view.findViewById(R.id.recyclerViewChat);
        editTextMessage = view.findViewById(R.id.editTextMessage);
        buttonSend = view.findViewById(R.id.buttonSend);
        chipHolland = view.findViewById(R.id.chipHolland);
        chipIndustry = view.findViewById(R.id.chipIndustry);
        chipInfo = view.findViewById(R.id.chipInfo);

        messageList = new ArrayList<>();
        chatAdapter = new ChatAdapter(messageList);

        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        recyclerViewChat.setLayoutManager(layoutManager);
        recyclerViewChat.setAdapter(chatAdapter);
        viewModel = new ViewModelProvider(this, 
            new ViewModelProvider.AndroidViewModelFactory(requireActivity().getApplication())).get(ChatBotViewModel.class);


        observeViewModel();

        addInitialBotMessage();

        buttonSend.setOnClickListener(v -> sendMessage());

        setupSuggestionChips();


        View topBar = view.findViewById(R.id.toolbar);
        if (topBar != null) {
            ImageButton btnBack = topBar.findViewById(R.id.btnBack);
            if (btnBack != null) {
                btnBack.setOnClickListener(v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());
            }
        }

        return view;
    }

    private void observeViewModel() {

        viewModel.getBotResponse().observe(getViewLifecycleOwner(), response -> {
            if (response != null && !response.isEmpty()) {

                removeLoadingMessage();

                addMessage(new Message(response, Message.TYPE_RECEIVED));
            }
        });


        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {

                removeLoadingMessage();
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
                addMessage(new Message("Xin lỗi, đã có lỗi xảy ra. Vui lòng thử lại sau.", Message.TYPE_RECEIVED));
            }
        });


        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            buttonSend.setEnabled(!isLoading);
            if (isLoading) {

                addLoadingMessage();
            } else {

                removeLoadingMessage();
            }
        });
    }

    private void addLoadingMessage() {
        if (loadingMessageIndex == -1) {
            Message loadingMsg = new Message("Đang suy nghĩ...", Message.TYPE_RECEIVED);
            messageList.add(loadingMsg);
            loadingMessageIndex = messageList.size() - 1;
            chatAdapter.notifyItemInserted(loadingMessageIndex);
            recyclerViewChat.scrollToPosition(loadingMessageIndex);
        }
    }

    private void removeLoadingMessage() {
        if (loadingMessageIndex >= 0 && loadingMessageIndex < messageList.size()) {
            messageList.remove(loadingMessageIndex);
            chatAdapter.notifyItemRemoved(loadingMessageIndex);
            loadingMessageIndex = -1;

            chatAdapter.notifyItemRangeChanged(0, messageList.size());
        }
    }

    private void setupSuggestionChips() {
        View.OnClickListener chipClickListener = v -> {
            Chip chip = (Chip) v;
            String suggestion = chip.getText().toString();
            addMessage(new Message(suggestion, Message.TYPE_SENT));
            askQuestion(suggestion);
        };

        chipHolland.setOnClickListener(chipClickListener);
        chipIndustry.setOnClickListener(chipClickListener);
        chipInfo.setOnClickListener(chipClickListener);
    }

    private void addInitialBotMessage() {
        messageList.add(new Message("Xin chào! Tôi là trợ lý tư vấn. Tôi có thể giúp gì cho bạn?", Message.TYPE_RECEIVED));
        chatAdapter.notifyItemInserted(messageList.size() - 1);
    }

    private void sendMessage() {
        String messageText = editTextMessage.getText().toString().trim();
        if (!messageText.isEmpty()) {
            addMessage(new Message(messageText, Message.TYPE_SENT));
            editTextMessage.setText("");
            askQuestion(messageText);
        }
    }

    private void addMessage(Message message) {
        messageList.add(message);
        chatAdapter.notifyItemInserted(messageList.size() - 1);
        recyclerViewChat.scrollToPosition(messageList.size() - 1);
    }


    private void askQuestion(String userMessage) {
        viewModel.askQuestion(userMessage);
    }
}
