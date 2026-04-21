
___
# document-html-converter

Convert documents such as HWP(HWPX), PDF, XLS(XLSX), PPT(PPTX), DOC(DOCX) to HTML.


## HWP example
| Original FILE | Converted to HTML |
| -------- | -------- | 
| <img src="https://github.com/madhatter0103/storage/blob/main/%EC%9B%90%EB%B3%B8_hwp.jpg"  width="400" /> | <img src="https://github.com/madhatter0103/storage/blob/main/%ED%99%94%EB%A9%B4%20%EC%BA%A1%EC%B2%98_hwp.jpg"  width="400" /> | 



## PDF example
| Original FILE | Converted to HTML |
| -------- | -------- | 
| <img src="https://github.com/madhatter0103/storage/blob/main/%EC%9B%90%EB%B3%B8_pdf.jpg"  width="400" /> | <img src="https://github.com/madhatter0103/storage/blob/main/%ED%99%94%EB%A9%B4%20%EC%BA%A1%EC%B2%98_pdf.jpg"  width="400" /> | 



## Rendering Drawing Objects(HWPX) example
| Original FILE | Converted to HTML |
| -------- | -------- | 
| <img src="https://github.com/madhatter0103/storage/blob/main/%EC%9B%90%EB%B3%B8_hwpx_%EB%8F%84%ED%98%95.jpg"  width="400" /> | <img src="https://github.com/madhatter0103/storage/blob/main/%ED%99%94%EB%A9%B4%20%EC%BA%A1%EC%B2%98_hwpx_%EB%8F%84%ED%98%95.jpg"  width="400" /> | 



## Usage

```java
System.setProperty("java.util.Arrays.useLegacyMergeSort", "true");
System.setProperty("java.awt.headless", "true");

String extension = FilenameUtils.getExtension(file.getOriginalFilename());

File sourcefile = new File(String.format("%s/%s.%s", fileTempPath, UUID.randomUUID().toString().replace("-",""), extension));
file.transferTo(sourcefile);

try {
    DocumentHtmlConverterResult result = DocumentHtmlConverter.convert(sourcefile.getCanonicalPath());
    if(result.getStatusCode() != 0) {
        model.put("sourceTitle", file.getOriginalFilename());
        model.put("statusCode", result.getStatusCode());
        model.put("message", result.getMessage());
    } else {
        model.put("sourceTitle", file.getOriginalFilename());
        model.put("sourcePages", result.getPages());
        model.put("globalStyle", getGlobalClassStyle(result.getClassStyles(), extension));
    }
    

} catch (Exception ex) {
    model.put("sourceTitle", file.getOriginalFilename());
    model.put("statusCode", -1);
    model.put("message", ex.getMessage());
    ex.printStackTrace();
}
```
```html
<style type="text/css">
		<#if globalStyle?has_content>${globalStyle}</#if>
</style>
```
```html
<div id="source" class="source" style="margin:auto;transform-origin: 0% 0%;">
  <#if sourcePages?has_content>
    <#list sourcePages as sourcePage>
      ${sourcePage}
    </#list>
  </#if>
</div>
```

