function changeDateItem(){
    // const automatic = document.getElementById("automatic");
    // const manual = document.getElementById("manual");
    const quartz = document.getElementById("quartz");

    const maintenanceItem =
        document.getElementById("maintenanceItem");
    const batteryItem =
        document.getElementById("batteryItem");

        //クォーツ
        if(quartz.checked){
            maintenanceItem.style.display = "none";
            batteryItem.style.display = "block";
        }else{
            //自動巻き手巻き
            maintenanceItem.style.display = "block";
            batteryItem.style.display = "none";
        }
    }

        //駆動方式が変更された時
        document.querySelectorAll(".driveType").forEach(function(radio){
            radio.addEventListener("change",changeDateItem);
        });

        //画面を開いた時
        // changeDateItem();
        const quartz = document.getElementById("quartz");
        if(quartz){
            changeDateItem();
        }


        function goToList(){
            window.location.href = "/watches";
        }




         //キャンセルボタン
        // document.getElementById("cancelButton")
        // .addEventListener("click",goToList);
        const cancelButton = document.getElementById("cancelButton");

        if(cancelButton){
            cancelButton.addEventListener("click",goToList);
        }


        //×ボタン
        // document.getElementById("closeButton")
        // .addEventListener("click",goToList);

        const closeButton = document.getElementById("closeButton");

        if(closeButton){
        closeButton.addEventListener("click",goToList);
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
        watchCards.forEach(function(card){
            card.addEventListener("click",function(){
                const id = card.dataset.id;
                window.location.href = "/watches/detail?id=" + id;
            });
        });

        // 稼働ボタンをクリック

document.querySelectorAll(".watch-action")
    .forEach(function(action){
        action.addEventListener("click",function(event){
            event.stopPropagation();
        });
    });

    const params = new URLSearchParams(window.location.search);
    const usedId = params.get("usedId");

    if(usedId){
        const card = document.querySelector(
            `.watch-card[data-id="${usedId}"]`
        );

        if(card){
            card.scrollIntoView({
                behavior: "smooth",
                block:"center"
            });
        }
    }