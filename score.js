window.onload = async () => {
  const params = new URLSearchParams(window.location.search);
  const player = params.get("player") || "Player";
  const score = parseInt(params.get("score")) || 0;
  const correct = parseInt(params.get("correct")) || 0;
  const incorrect = parseInt(params.get("incorrect")) || 0;

  // Display results
  document.getElementById("playerDisplay").textContent = `Player: ${player}`;
  document.getElementById("finalScore").textContent = `Score: ${score} | ✅ Correct: ${correct} | ❌ Incorrect: ${incorrect}`;

  // Stars for score
  const starDiv = document.getElementById("stars");
  const starCount = Math.min(5, Math.ceil(score / 20));
  for (let i = 0; i < starCount; i++) {
    const star = document.createElement("span");
    star.textContent = "⭐";
    starDiv.appendChild(star);
  }

  // ✅ Automatically submit score to backend
  try {
    const response = await fetch("http://localhost:8085/submitScore", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        player: player,
        score: score,
        correct: correct,
        incorrect: incorrect,
        timestamp: new Date().toISOString()
      })
    });

    if (!response.ok) {
      console.error("Failed to submit score:", response.statusText);
    } else {
      console.log("✅ Score submitted successfully");
    }
  } catch (err) {
    console.error("⚠️ Error submitting score:", err);
  }

  // Still keep CSV download button (optional)
  const csvContent = `Player,Score,Correct,Incorrect\n${player},${score},${correct},${incorrect}`;
  const blob = new Blob([csvContent], { type: "text/csv;charset=utf-8;" });
  const url = URL.createObjectURL(blob);
  const btn = document.createElement("button");
  btn.textContent = "Download Data for Tableau";
  btn.onclick = () => {
    const a = document.createElement("a");
    a.href = url;
    a.download = `RiddleScore_${player}.csv`;
    a.click();
  };
  document.querySelector(".container").appendChild(btn);
};
