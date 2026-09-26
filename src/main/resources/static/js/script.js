function changeDateItem() {
    // const automatic = document.getElementById("automatic");
    // const manual = document.getElementById("manual");
    const quartz = document.getElementById("quartz");

    const maintenanceItem =
        document.getElementById("maintenanceItem");
    const batteryItem =
        document.getElementById("batteryItem");

    //クォーツ
    if (quartz.checked) {
        maintenanceItem.style.display = "none";
        batteryItem.style.display = "block";
    } else {
        //自動巻き手巻き
        maintenanceItem.style.display = "block";
        batteryItem.style.display = "none";
    }
}

//駆動方式が変更された時
document.querySelectorAll(".driveType").forEach(function (radio) {
    radio.addEventListener("change", changeDateItem);
});

//画面を開いた時
// changeDateItem();
const quartz = document.getElementById("quartz");
if (quartz) {
    changeDateItem();
}


function goToList() {
    window.location.href = "/watches";
}




//キャンセルボタン
// document.getElementById("cancelButton")
// .addEventListener("click",goToList);
const cancelButton = document.getElementById("cancelButton");

if (cancelButton) {
    cancelButton.addEventListener("click", goToList);
}


//×ボタン
// document.getElementById("closeButton")
// .addEventListener("click",goToList);

const closeButton = document.getElementById("closeButton");

if (closeButton) {
    closeButton.addEventListener("click", goToList);
}

//

// //キャンセルボタン
// document.getElementById("cancelButton")
// .addEventListener("click",function(){
//     window.location.href = "/watches";
// });

// //×ボタン
// document.getElementById("closeButton")
// .addEventListener("click",function(){
//     window.location.href = "/watches";
// });

//-----------------------
//時計カード
//-----------------------

const watchCards = document.querySelectorAll(".watch-card");
watchCards.forEach(function (card) {
    card.addEventListener("click", function () {
        const id = card.dataset.id;
        window.location.href = "/watches/detail?id=" + id;
    });
});

// 稼働ボタンをクリック

document.querySelectorAll(".watch-action")
    .forEach(function (action) {
        action.addEventListener("click", function (event) {
            event.stopPropagation();
        });
    });


//listで稼働チェック後、スクロール位置をカードへ
// const params = new URLSearchParams(window.location.search);
// const usedId = params.get("usedId");

// if (usedId) {
//     const card = document.querySelector(
//         `.watch-card[data-id="${usedId}"]`
//     );

//     if (card) {
//         card.scrollIntoView({
//             behavior: "smooth",
//             block: "center"
//         });
//     }
// }

//listの稼働ボタン

document.querySelectorAll(".checkedForm").forEach(function (form) {
    form.addEventListener("submit", function (event) {

        //通常のフォーム送信を止める
        event.preventDefault();

        //フォームに入っているidを取得
        const formData = new FormData(form);


        //裏側でPOSTする
        fetch(form.action, {
            method: "POST",
            body: formData
        })
            .then(function (response) {
                //http通信の成功を確認
                if(!response.ok){
                    throw new Error("稼働記録に失敗しました");
                }

                //このフォームが入っている時計カードを取得
                const card = form.closest(".watch-card");

                //ボタンを取得
                const button =
                    form.querySelector(".watch-use-button");
                //稼働情報を取得
                const status = card.querySelector(".use-status");

                //ボタンを「稼働済み」に変更
                button.innerHTML = "✓";
                //稼働ボタンの見た目を変更
                // button.classList.add("used-button");

                //もう押下できないようにする
                button.disabled = true;

                //稼働状況を「今日」に変更
                status.textContent = "今日 稼働";
            })
            .catch(function(error){
                //通信失敗
                alert("稼働記録に失敗しました");
            });
    });
});

//--------------------
//detailの稼働ボタン
//--------------------

const checkedForm = document.getElementById("checkedForm");
if(checkedForm){
    checkedForm.addEventListener("submit", function (event){

 //通常のフォーム送信を止める
        event.preventDefault();

        //フォームに入っているidを取得
        const formData = new FormData(checkedForm);

                //ボタンを取得
                const button =
                    document.getElementById("detailUseButton");
                   //稼働情報を取得
                const status =
                    document.querySelector(".use-status");


        //裏側でPOSTする
        fetch(checkedForm.action, {
            method: "POST",
            body: formData
        })
            .then(function (response) {
                //http通信の成功を確認
                if(!response.ok){
                    throw new Error("稼働記録に失敗しました");
                }

                //ボタンを「稼働済み」に変更
                button.textContent = "✓ 今日の稼働を記録済み";
                //稼働ボタンの見た目を変更
                // button.classList.add("used-button");

                button.classList.remove("detail-use-button");
                button.classList.add("detail-used-button");
                checkedForm.classList.add("recorded");


                //もう押下できないようにする
                button.disabled = true;

                //稼働状況を「今日」に変更
                status.textContent = "今日稼働";

                const lastUsedAt = document.getElementById("lastUsedAt");

                if(lastUsedAt){
                    const today = new Date();

                    const year = today.getFullYear();
                    const month = String(today.getMonth() + 1).padStart(2, "0");
                    const day = String(today.getDate()).padStart(2, "0");

                    lastUsedAt.textContent = year + "." + month + "." +day;
                }



                // //このフォームが入っている時計カードを取得
                // const card = form.closest(".watch-card");

            })
            .catch(function(error){
                //通信失敗
                alert("稼働記録に失敗しました");
            });
    });
}


