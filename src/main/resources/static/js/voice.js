
let mediaRecorder;
let audioChunks = [];
let microphoneStream;
let sessionId = crypto.randomUUID();

async function startRecording() {

    try {

        microphoneStream =
            await navigator.mediaDevices.getUserMedia({
                audio: true
            });

        audioChunks = [];

        let options = {};

        if (MediaRecorder.isTypeSupported("audio/webm")) {
            options.mimeType = "audio/webm";
        }

        mediaRecorder = new MediaRecorder(
            microphoneStream,
            options
        );

        mediaRecorder.ondataavailable = (event) => {

            if (event.data.size > 0) {
                audioChunks.push(event.data);
            }
        };

        mediaRecorder.onstop = async () => {

            const audioBlob = new Blob(audioChunks, {
                type: mediaRecorder.mimeType
            });

            await uploadVoice(audioBlob);

        };

        mediaRecorder.start();

        document.getElementById("status").innerText =
            "Listening... Speak now";

        document.getElementById("startBtn").disabled = true;

        document.getElementById("stopBtn").disabled = false;

    } catch (error) {

        console.error(error);

        alert("Microphone permission is required");

    }
}

function stopRecording() {

    if (mediaRecorder &&
        mediaRecorder.state !== "inactive") {

        mediaRecorder.stop();

    }

    if (microphoneStream) {

        microphoneStream.getTracks().forEach(track => {
            track.stop();
        });

    }

    document.getElementById("status").innerText =
        "Processing your voice...";

    document.getElementById("stopBtn").disabled = true;
}

async function uploadVoice(audioBlob) {

    try {

        const formData = new FormData();

        const extension =
            audioBlob.type.includes("webm") ? "webm" : "wav";

        formData.append(
            "audio",
            audioBlob,
            "ganesh-voice." + extension
        );

        formData.append("sessionId", sessionId);

        const response = await fetch(
            "/api/voice/ask",
            {
                method: "POST",
                body: formData
            }
        );

        if (!response.ok) {

            const error = await response.json();

            throw new Error(error.message || "Voice processing failed");
        }

        const result = await response.json();

        document.getElementById("userMessage").innerHTML = "";

        document.getElementById("aiMessage").innerHTML = "";

        addMessage("user", result.userSpeech);

        addMessage("assistant", result.aiReply);

        // Play AI generated voice
        const audioPlayer = document.getElementById("aiAudio");

        audioPlayer.src = result.audioUrl;

        await audioPlayer.play();

        document.getElementById("status").innerText =
            "AI response completed. You can speak again.";

    } catch (error) {

        console.error(error);

        document.getElementById("status").innerText =
            error.message;

    } finally {

        document.getElementById("startBtn").disabled = false;

        document.getElementById("stopBtn").disabled = true;

    }
}

function addMessage(role, text) {

    const div = document.createElement("div");

    div.className = "message " + role;

    const title = document.createElement("strong");

    title.textContent =
        role === "user" ? "You: " : "AI Assistant: ";

    const content = document.createElement("span");

    content.textContent = text;

    div.appendChild(title);
    div.appendChild(content);

    if (role === "user") {

        document.getElementById("userMessage").appendChild(div);

    } else {

        document.getElementById("aiMessage").appendChild(div);

    }
}
