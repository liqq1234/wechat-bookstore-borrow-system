import storage from './storage';
import menu from './menu';

export function isAuth(tableName, key) {
    let role = storage.get("role");
    if(!role) {
        role = '管理员';
    }
    const menus = menu.list();
    for(let i=0; i<menus.length; i++) {
        if(menus[i].roleName === role) {
            for(let j=0; j<menus[i].backMenu.length; j++) {
                for(let k=0; k<menus[i].backMenu[j].child.length; k++) {
                    if(tableName === menus[i].backMenu[j].child[k].tableName) {
                        let buttons = menus[i].backMenu[j].child[k].buttons.join(',');
                        return buttons.indexOf(key) !== -1;
                    }
                }
            }
        }
    }
    return false;
}

export function getCurDateTime() {
    let currentTime = new Date(),
    year = currentTime.getFullYear(),
    month = currentTime.getMonth() + 1 < 10 ? '0' + (currentTime.getMonth() + 1) : currentTime.getMonth() + 1,
    day = currentTime.getDate() < 10 ? '0' + currentTime.getDate() : currentTime.getDate(),
    hour = currentTime.getHours() < 10 ? '0' + currentTime.getHours() : currentTime.getHours(),
    minute = currentTime.getMinutes() < 10 ? '0' + currentTime.getMinutes() : currentTime.getMinutes(),
    second = currentTime.getSeconds() < 10 ? '0' + currentTime.getSeconds() : currentTime.getSeconds();
    return year + "-" + month + "-" + day + " " + hour + ":" + minute + ":" + second;
}

export function getCurDate() {
    let currentTime = new Date(),
    year = currentTime.getFullYear(),
    month = currentTime.getMonth() + 1 < 10 ? '0' + (currentTime.getMonth() + 1) : currentTime.getMonth() + 1,
    day = currentTime.getDate() < 10 ? '0' + currentTime.getDate() : currentTime.getDate();
    return year + "-" + month + "-" + day;
}
