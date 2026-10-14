  # noqa: E501

from __future__ import annotations
import pprint
import re  # noqa: F401
import json

from pydantic import BaseModel, ConfigDict, Field, field_validator
from typing import Any, ClassVar, Dict, List
from typing_extensions import Annotated
from wxcount_iam_client.models.kb_category_acl_view import KbCategoryAclView
from typing import Optional, Set
from typing_extensions import Self
from pydantic_core import to_jsonable_python

class VisibleCategoriesRequest(BaseModel):
     # noqa: E501
    subject_user_id: Annotated[str, Field(min_length=1, strict=True)] = Field(alias="subjectUserId")
    tenant_code: Annotated[str, Field(min_length=1, strict=True)] = Field(alias="tenantCode")
    views: Annotated[List[KbCategoryAclView], Field(min_length=0, max_length=500)]
    __properties: ClassVar[List[str]] = ["subjectUserId", "tenantCode", "views"]

    @field_validator('subject_user_id')
    def subject_user_id_validate_regular_expression(cls, value):

        if not isinstance(value, str):
            value = str(value)

        if not re.match(r"[A-Za-z0-9_-]{21}", value):
            raise ValueError(r"must validate the regular expression /[A-Za-z0-9_-]{21}/")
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

        _items = []
        if self.views:
            for _item_views in self.views:
                if _item_views:
                    _items.append(_item_views.to_dict())
            _dict['views'] = _items
        return _dict

    @classmethod
    def from_dict(cls, obj: Optional[Dict[str, Any]]) -> Optional[Self]:

        if obj is None:
            return None

        if not isinstance(obj, dict):
            return cls.model_validate(obj)

        _obj = cls.model_validate({
            "subjectUserId": obj.get("subjectUserId"),
            "tenantCode": obj.get("tenantCode"),
            "views": [KbCategoryAclView.from_dict(_item) for _item in obj["views"]] if obj.get("views") is not None else None
        })
        return _obj
