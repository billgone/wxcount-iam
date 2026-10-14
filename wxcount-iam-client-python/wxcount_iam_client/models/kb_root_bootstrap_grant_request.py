  # noqa: E501

from __future__ import annotations
import pprint
import re  # noqa: F401
import json

from pydantic import BaseModel, ConfigDict, Field, field_validator
from typing import Any, ClassVar, Dict, List
from typing_extensions import Annotated
from typing import Optional, Set
from typing_extensions import Self
from pydantic_core import to_jsonable_python

class KbRootBootstrapGrantRequest(BaseModel):
     # noqa: E501
    creator_user_id: Annotated[str, Field(min_length=1, strict=True)] = Field(alias="creatorUserId")
    kb_root_category_id: Annotated[str, Field(min_length=1, strict=True)] = Field(alias="kbRootCategoryId")
    tenant_code: Annotated[str, Field(min_length=1, strict=True)] = Field(alias="tenantCode")
    __properties: ClassVar[List[str]] = ["creatorUserId", "kbRootCategoryId", "tenantCode"]

    @field_validator('creator_user_id')
    def creator_user_id_validate_regular_expression(cls, value):

        if not isinstance(value, str):
            value = str(value)

        if not re.match(r"[A-Za-z0-9_-]{21}", value):
            raise ValueError(r"must validate the regular expression /[A-Za-z0-9_-]{21}/")
        return value

    @field_validator('kb_root_category_id')
    def kb_root_category_id_validate_regular_expression(cls, value):

        if not isinstance(value, str):
            value = str(value)

        if not re.match(r"\d+", value):
            raise ValueError(r"must validate the regular expression /\d+/")
        return value

    model_config = ConfigDict(
        validate_by_name=True,
        validate_by_alias=True,
        validate_assignment=True,
        protected_namespaces=(),
    )

    def to_str(self) -> str:

        return pprint.pformat(self.model_dump(by_alias=True))

    def to_json(self) -> str:

        return json.dumps(to_jsonable_python(self.to_dict()))

    @classmethod
    def from_json(cls, json_str: str) -> Optional[Self]:

        return cls.from_dict(json.loads(json_str))

    def to_dict(self) -> Dict[str, Any]:

        excluded_fields: Set[str] = set([
        ])

        _dict = self.model_dump(
            by_alias=True,
            exclude=excluded_fields,
            exclude_none=True,
        )
        return _dict

    @classmethod
    def from_dict(cls, obj: Optional[Dict[str, Any]]) -> Optional[Self]:

        if obj is None:
            return None

        if not isinstance(obj, dict):
            return cls.model_validate(obj)

        _obj = cls.model_validate({
            "creatorUserId": obj.get("creatorUserId"),
            "kbRootCategoryId": obj.get("kbRootCategoryId"),
            "tenantCode": obj.get("tenantCode")
        })
        return _obj
