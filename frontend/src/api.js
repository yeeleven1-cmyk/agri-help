export async function api(path, method='GET', data) {
 const options={method, credentials:'same-origin'};
 if(data instanceof FormData) options.body=data;
 else if(data!==undefined){options.headers={'Content-Type':'application/json'};options.body=JSON.stringify(data);}
 const response=await fetch('/api'+path,options);
 const text=await response.text();
 let result;try{result=text?JSON.parse(text):{};}catch{throw Error('服务返回异常，请检查后端连接');}
 if(!response.ok)throw Error(result.message||'操作失败，请稍后重试');
 return result;
}
