function goToDetail(){
    const id = document.getElementById("watchId").value;
    window.location.href = "/watches/detail?id=" + id;
}
const cancelButton = document.getElementById("cancelButton");

        if(cancelButton){
            cancelButton.addEventListener("click",goToDetail);
        }

const closeButton = document.getElementById("closeButton");

        if(closeButton){
        closeButton.addEventListener("click",goToDetail);
        }